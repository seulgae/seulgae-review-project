package com.seulgae.review.performance.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

/**
 * 성능 과제에서 DB 조회 방식과 응답 DTO 조립 방식을 독립적으로 선택한다.
 *
 * @param strategy DB 조회 상한을 결정하는 방식
 * @param limit 응답으로 반환할 최대 리뷰 건수
 * @param assembly 응답 DTO를 순차 또는 병렬로 조립하는 방식
 * @author seulgae
 * @version 1.0, 성능 과제 전용 요청 DTO 추가
 * @see "None"
 */
@Builder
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
}
