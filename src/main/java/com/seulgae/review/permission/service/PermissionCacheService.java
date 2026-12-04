package com.seulgae.review.permission.service;

import com.seulgae.review.permission.dto.request.PermissionLookupRequestDTO;
import com.seulgae.review.permission.dto.response.PermissionResponseDTO;
import java.util.List;

/**
 * 로그인 사용자의 권한을 AS-IS(DB 적재) 또는 TO-BE(Redis 캐시) 구조로 조회한다.
 *
 * @author seulgae
 * @version 1.0, Redis 권한 캐시 과제 서비스 계약 정의
 * @see "None"
 */
public interface PermissionCacheService {

    /**
     * 요청한 구조로 사용자 권한을 조회하고 구간별 시간을 측정한다.
     *
     * @param request 사용자 식별자와 조회 구조
     * @return 사용자 권한과 측정값
     */
    Measurement lookup(PermissionLookupRequestDTO request);

    /**
     * Redis 전체 권한 목록 캐시를 지운다.
     */
    void evictCache();

    /**
     * 캐시 사용 여부다.
     *
     * @author seulgae
     * @version 1.0, 캐시 상태 정의
     * @see Measurement
     */
    enum CacheStatus {
        /** AS-IS: 캐시를 쓰지 않는다. */
        BYPASS,
        /** 캐시가 없어 이 요청이 적재했다. */
        MISS,
        /** 다른 요청이 적재하는 동안 기다렸다. */
        WAIT,
        /** 캐시를 그대로 썼다. */
        HIT
    }

    /**
     * 사용자 권한과 한 번의 요청에서 측정한 구간별 시간이다.
     *
     * @param permissions 사용자가 볼 수 있는 권한
     * @param cacheStatus 캐시 사용 여부
     * @param loadedRows 이 요청에서 DB나 Redis에 적재한 행 수
     * @param userApiNanos 사용자 권한 API 시간
     * @param allApiNanos 전체 권한 목록 API 시간
     * @param loadNanos DB 또는 Redis 적재 시간(대기 포함)
     * @param lookupNanos 권한 코드로 조회한 시간
     * @author seulgae
     * @version 1.0, 권한 조회 측정 결과 정의
     * @see PermissionCacheService
     */
    record Measurement(List<PermissionResponseDTO> permissions, CacheStatus cacheStatus, int loadedRows,
                       long userApiNanos, long allApiNanos, long loadNanos, long lookupNanos) {
    }
}
