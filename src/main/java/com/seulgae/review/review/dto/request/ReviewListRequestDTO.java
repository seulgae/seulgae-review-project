package com.seulgae.review.review.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Builder;

/**
 * 최근 리뷰 목록에서 한 번에 조회할 건수를 전달한다.
 *
 * @param limit 최대 조회 건수
 * @author seulgae
 * @version 1.0, 리뷰 목록 요청 DTO 추가
 * @see "None"
 */
@Builder
public record ReviewListRequestDTO(
        @Min(1) @Max(100)
        @Schema(description = "최대 조회 건수", defaultValue = "20")
        Integer limit
) {
    /**
     * 조회 건수가 생략되면 기본값 20을 적용한다.
     *
     * @param limit 요청에서 지정한 최대 조회 건수
     */
    public ReviewListRequestDTO {
        if (limit == null) {
            limit = 20;
        }
    }
}
