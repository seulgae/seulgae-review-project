package com.seulgae.review.performance.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 1. 요청 DTO에 조회 방식, 응답 건수, 조립 방식을 먼저 정의한다.
 * 조회 방식은 필수로 두고, 나머지 항목은 생성자에서 기본값을 정한다.
 *
 * @param strategy DB 조회 상한을 결정하는 방식
 * @param limit 응답으로 반환할 최대 리뷰 건수
 * @param assembly 응답 DTO를 순차 또는 병렬로 조립하는 방식
 * @author seulgae
 * @version 1.0, 성능 과제 전용 요청 DTO 추가
 * @see "None"
 */
public record ReviewPerformanceRequestDTO(
        @NotNull @Schema(description = "DB 조회 방식")
        Strategy strategy,
        @Min(1) @Max(100) @Schema(description = "최대 응답 건수", defaultValue = "20")
        Integer limit,
        @Schema(description = "응답 DTO 조립 방식", defaultValue = "SEQUENTIAL")
        Assembly assembly
) {
    /**
     * 조회 건수와 조립 방식이 생략됐을 때 적용할 기본값을 설정한다.
     *
     * @param strategy DB 조회 방식
     * @param limit 최대 응답 건수
     * @param assembly 응답 DTO 조립 방식
     */
    public ReviewPerformanceRequestDTO {
        if (limit == null) {
            limit = 20;
        }
        if (assembly == null) {
            assembly = Assembly.SEQUENTIAL;
        }
    }

    /**
     * 과제에서 비교하는 DB 조회 방식이다.
     *
     * @author seulgae
     * @version 1.0, 기준선과 제한 조회 정의
     * @see "None"
     */
    public enum Strategy {
        BASELINE, OPTIMIZED
    }

    /**
     * 메모리에 올라온 행을 응답 DTO로 변환하는 방식이다.
     *
     * @author seulgae
     * @version 1.0, 순차와 병렬 조립 모드 정의
     * @see "None"
     */
    public enum Assembly {
        SEQUENTIAL, PARALLEL
    }

    /**
     * DTO 생성에 사용할 새 빌더를 반환한다.
     *
     * @return 필드 값을 담을 빌더
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 필드 값을 모아 ReviewPerformanceRequestDTO를 생성한다.
     *
     * @author seulgae
     * @version 1.0, DTO 빌더 직접 구현
     * @see ReviewPerformanceRequestDTO
     */
    @Setter
    @Accessors(fluent = true, chain = true)
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Builder {

        private Strategy strategy;
        private Integer limit;
        private Assembly assembly;

        /**
         * 수집한 값으로 DTO를 만든다.
         *
         * @return 생성된 DTO
         */
        public ReviewPerformanceRequestDTO build() {
            return new ReviewPerformanceRequestDTO(strategy, limit, assembly);
        }
    }
}
