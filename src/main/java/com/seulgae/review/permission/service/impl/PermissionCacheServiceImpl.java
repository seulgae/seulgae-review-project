package com.seulgae.review.permission.service.impl;

import com.seulgae.review.permission.client.PermissionApiClient;
import com.seulgae.review.permission.client.PermissionItem;
import com.seulgae.review.permission.dto.request.PermissionLookupRequestDTO;
import com.seulgae.review.permission.dto.request.PermissionLookupRequestDTO.Strategy;
import com.seulgae.review.permission.dto.response.PermissionResponseDTO;
import com.seulgae.review.permission.service.PermissionCacheService;
import com.seulgae.review.permission.service.PermissionResponseAssembler;
import com.seulgae.review.permission.store.PermissionDbStore;
import com.seulgae.review.permission.store.PermissionRedisStore;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 사용자 권한 API로 권한 코드를 받고, 전체 권한 목록을 DB 또는 Redis에서 찾아 응답한다.
 *
 * @author seulgae
 * @version 1.0, AS-IS·TO-BE 권한 조회 구현
 * @see PermissionCacheService
 */
@Service
public class PermissionCacheServiceImpl implements PermissionCacheService {

    private final PermissionApiClient permissionApiClient;
    private final PermissionDbStore dbStore;
    private final PermissionRedisStore redisStore;

    public PermissionCacheServiceImpl(PermissionApiClient permissionApiClient, PermissionDbStore dbStore,
                                      PermissionRedisStore redisStore) {
        this.permissionApiClient = permissionApiClient;
        this.dbStore = dbStore;
        this.redisStore = redisStore;
    }

    /** {@inheritDoc} */
    @Override
    public Measurement lookup(PermissionLookupRequestDTO request) {
        // 1. 두 구조 모두 로그인할 때마다 사용자 권한 코드만 받는다.
        long userApiStart = System.nanoTime();
        var codes = permissionApiClient.fetchUserPermissionCodes(request.userId());
        long userApiNanos = System.nanoTime() - userApiStart;

        return request.strategy() == Strategy.AS_IS
                ? lookupFromDb(codes, userApiNanos)
                : lookupFromRedis(codes, userApiNanos);
    }

    /** {@inheritDoc} */
    @Override
    public void evictCache() {
        redisStore.evict();
    }

    /** AS-IS: 매번 전체 목록 API → DB 전체 재적재 → IN 조회. */
    private Measurement lookupFromDb(List<String> codes, long userApiNanos) {
        long apiStart = System.nanoTime();
        var all = permissionApiClient.fetchAll();
        long loadStart = System.nanoTime();
        dbStore.replaceAll(all);
        long lookupStart = System.nanoTime();
        var items = dbStore.findByCodes(codes);
        long end = System.nanoTime();
        return new Measurement(toResponses(items), CacheStatus.BYPASS, all.size(), userApiNanos,
                loadStart - apiStart, lookupStart - loadStart, end - lookupStart);
    }

    /** TO-BE: 캐시가 없을 때만 전체 목록 API → Redis 적재, 이후 HMGET. */
    private Measurement lookupFromRedis(List<String> codes, long userApiNanos) {
        var status = CacheStatus.HIT;
        var load = new PermissionRedisStore.LoadResult(false, 0, 0, 0, 0);
        if (!redisStore.exists()) {
            load = redisStore.loadIfAbsent(permissionApiClient::fetchAll);
            status = load.loaded() ? CacheStatus.MISS : CacheStatus.WAIT;
        }
        long lookupStart = System.nanoTime();
        var items = redisStore.findByCodes(codes);
        long lookupNanos = System.nanoTime() - lookupStart;
        return new Measurement(toResponses(items), status, load.loadedRows(), userApiNanos,
                load.apiNanos(), load.loadNanos() + load.waitNanos(), lookupNanos);
    }

    private static List<PermissionResponseDTO> toResponses(List<PermissionItem> items) {
        return items.stream().map(PermissionResponseAssembler::toResponse).toList();
    }
}
