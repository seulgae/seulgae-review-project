package com.seulgae.review.permission.store;

import com.seulgae.review.permission.client.PermissionItem;
import com.seulgae.review.permission.config.PermissionCacheProperties;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * TO-BE: 전체 권한 목록을 Redis Hash(권한 코드 → 권한 JSON)에 담고 HMGET으로 필요한 항목만 꺼낸다.
 *
 * @author seulgae
 * @version 1.0, TO-BE Redis 캐시 구조 구현
 * @see PermissionCacheProperties
 */
@Component
public class PermissionRedisStore {

    /** 락 값이 내 토큰일 때만 지운다. 확인과 삭제를 Redis 안에서 한 번에 실행한다. */
    private static final RedisScript<Long> RELEASE_LOCK = RedisScript.of(
            "if redis.call('GET', KEYS[1]) == ARGV[1] then return redis.call('DEL', KEYS[1]) else return 0 end",
            Long.class);
    private static final long WAIT_POLL_MILLIS = 100;

    private final StringRedisTemplate redis;
    private final JsonMapper jsonMapper;
    private final PermissionCacheProperties properties;
    private final String key;
    private final String loadingKey;
    private final String lockKey;

    public PermissionRedisStore(StringRedisTemplate redis, JsonMapper jsonMapper,
                                PermissionCacheProperties properties) {
        this.redis = redis;
        this.jsonMapper = jsonMapper;
        this.properties = properties;
        this.key = properties.keyPrefix();
        this.loadingKey = key + ":loading";
        this.lockKey = key + ":lock";
    }

    /**
     * 전체 권한 목록 캐시가 있는지 확인한다.
     *
     * @return 캐시 키가 있으면 true
     */
    public boolean exists() {
        return Boolean.TRUE.equals(redis.hasKey(key));
    }

    /**
     * 캐시가 없을 때 한 요청만 전체 목록 API를 불러 적재하고, 나머지는 적재가 끝나기를 기다린다.
     *
     * @param fetchAll 전체 권한 목록 API 호출
     * @return 이 요청이 직접 적재했는지와 구간별 시간
     */
    public LoadResult loadIfAbsent(Supplier<List<PermissionItem>> fetchAll) {
        String token = UUID.randomUUID().toString();
        if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(lockKey, token, properties.lockTtl()))) {
            return waitForOtherLoader();
        }
        try {
            if (exists()) {
                return LoadResult.notLoaded(0);
            }
            long apiStart = System.nanoTime();
            var items = fetchAll.get();
            long loadStart = System.nanoTime();
            writeToLoadingKey(items);
            // 다 채운 임시 키를 RENAME으로 한 번에 교체한다. TTL도 함께 넘어간다.
            redis.rename(loadingKey, key);
            return new LoadResult(true, items.size(), loadStart - apiStart, System.nanoTime() - loadStart, 0);
        } finally {
            redis.execute(RELEASE_LOCK, List.of(lockKey), token);
        }
    }

    /**
     * 권한 코드로 필요한 항목만 HMGET으로 꺼낸다. 전체 목록에 없는 코드는 건너뛴다.
     *
     * @param codes 사용자 권한 코드
     * @return 요청한 코드 순서의 권한 목록
     */
    public List<PermissionItem> findByCodes(List<String> codes) {
        var result = new ArrayList<PermissionItem>(codes.size());
        int chunk = properties.lookupChunkSize();
        for (int from = 0; from < codes.size(); from += chunk) {
            List<Object> fields = new ArrayList<>(codes.subList(from, Math.min(from + chunk, codes.size())));
            redis.opsForHash().multiGet(key, fields).stream()
                    .filter(Objects::nonNull)
                    .map(json -> jsonMapper.readValue((String) json, PermissionItem.class))
                    .forEach(result::add);
        }
        return result;
    }

    /**
     * 캐시를 지워 다음 요청이 MISS부터 시작하게 한다.
     */
    public void evict() {
        redis.delete(List.of(key, loadingKey));
    }

    private void writeToLoadingKey(List<PermissionItem> items) {
        redis.delete(loadingKey);
        int chunk = properties.loadChunkSize();
        for (int from = 0; from < items.size(); from += chunk) {
            var map = new LinkedHashMap<String, String>();
            for (var item : items.subList(from, Math.min(from + chunk, items.size()))) {
                map.put(item.permCode(), jsonMapper.writeValueAsString(item));
            }
            redis.opsForHash().putAll(loadingKey, map);
        }
        redis.expire(loadingKey, properties.ttl());
    }

    private LoadResult waitForOtherLoader() {
        long start = System.nanoTime();
        long deadline = start + properties.waitTimeout().toNanos();
        while (System.nanoTime() < deadline) {
            if (exists()) {
                return LoadResult.notLoaded(System.nanoTime() - start);
            }
            try {
                Thread.sleep(WAIT_POLL_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        throw new CacheLoadTimeoutException("다른 요청의 권한 캐시 적재가 끝나지 않았습니다.");
    }

    /**
     * 적재 시도 결과와 구간별 시간이다.
     *
     * @param loaded 이 요청이 직접 적재했으면 true
     * @param loadedRows 적재한 권한 건수
     * @param apiNanos 전체 목록 API 호출 시간
     * @param loadNanos Redis 적재 시간
     * @param waitNanos 다른 요청의 적재를 기다린 시간
     * @author seulgae
     * @version 1.0, 캐시 적재 결과 정의
     * @see PermissionRedisStore
     */
    public record LoadResult(boolean loaded, int loadedRows, long apiNanos, long loadNanos, long waitNanos) {

        static LoadResult notLoaded(long waitNanos) {
            return new LoadResult(false, 0, 0, 0, waitNanos);
        }
    }

    /**
     * 다른 요청의 적재를 기다리다 시간이 초과됐다.
     *
     * @author seulgae
     * @version 1.0, 적재 대기 초과 정의
     * @see PermissionRedisStore
     */
    public static class CacheLoadTimeoutException extends RuntimeException {

        public CacheLoadTimeoutException(String message) {
            super(message);
        }
    }
}
