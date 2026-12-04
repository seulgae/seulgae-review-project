package com.seulgae.review.permission.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Redis 권한 캐시 과제의 데이터 규모, TTL, 분할 크기를 설정한다.
 *
 * @param totalCount 가짜 외부 API가 돌려주는 전체 권한 건수
 * @param userPermissionCount 사용자 한 명이 가진 권한 코드 수
 * @param apiDelay 가짜 외부 API 호출마다 추가할 네트워크 지연
 * @param keyPrefix Redis 키 접두사
 * @param ttl 전체 권한 목록 캐시 보관 시간
 * @param loadChunkSize DB INSERT와 Redis HSET을 나눌 건수
 * @param lookupChunkSize Redis HMGET 한 번에 넘길 권한 코드 수
 * @param lockTtl 적재 락이 자동으로 풀리는 시간
 * @param waitTimeout 다른 요청의 적재를 기다릴 최대 시간
 * @author seulgae
 * @version 1.0, Redis 권한 캐시 과제 설정 추가
 * @see "None"
 */
@ConfigurationProperties("assignment.permission")
public record PermissionCacheProperties(
        @DefaultValue("100000") int totalCount,
        @DefaultValue("50") int userPermissionCount,
        @DefaultValue("0ms") Duration apiDelay,
        @DefaultValue("review:assignment:permissions") String keyPrefix,
        @DefaultValue("12h") Duration ttl,
        @DefaultValue("1000") int loadChunkSize,
        @DefaultValue("500") int lookupChunkSize,
        @DefaultValue("5m") Duration lockTtl,
        @DefaultValue("30s") Duration waitTimeout
) {
}
