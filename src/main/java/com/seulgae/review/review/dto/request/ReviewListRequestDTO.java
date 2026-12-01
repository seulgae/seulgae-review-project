package com.seulgae.review.review.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 최근 리뷰 목록에서 한 번에 조회할 건수를 전달한다.
 *
 * @param limit 최대 조회 건수
 * @author seulgae
 * @version 1.0, 리뷰 목록 요청 DTO 추가
 * @see "None"
 */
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

    /**
     * DTO 생성에 사용할 새 빌더를 반환한다.
     *
     * @return 필드 값을 담을 빌더
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 필드 값을 모아 ReviewListRequestDTO를 생성한다.
     *
     * @author seulgae
     * @version 1.0, DTO 빌더 직접 구현
     * @see ReviewListRequestDTO
     */
    @Setter
    @Accessors(fluent = true, chain = true)
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Builder {

        private Integer limit;

        /**
         * 수집한 값으로 DTO를 만든다.
         *
         * @return 생성된 DTO
         */
        public ReviewListRequestDTO build() {
            return new ReviewListRequestDTO(limit);
        }
    }
}
