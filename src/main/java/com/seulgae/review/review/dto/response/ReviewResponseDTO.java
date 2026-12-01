package com.seulgae.review.review.dto.response;

import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * API와 JSP에 전달하는 리뷰 목록 항목이다.
 *
 * @param id 리뷰 식별자
 * @param title 리뷰 제목
 * @param createdAt 리뷰 생성 시각
 * @author seulgae
 * @version 1.0, 리뷰 목록 응답 DTO 분리
 * @see "None"
 */
public record ReviewResponseDTO(long id, String title, OffsetDateTime createdAt) {

    /**
     * DTO 생성에 사용할 새 빌더를 반환한다.
     *
     * @return 필드 값을 담을 빌더
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 필드 값을 모아 ReviewResponseDTO를 생성한다.
     *
     * @author seulgae
     * @version 1.0, DTO 빌더 직접 구현
     * @see ReviewResponseDTO
     */
    @Setter
    @Accessors(fluent = true, chain = true)
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Builder {

        private long id;
        private String title;
        private OffsetDateTime createdAt;

        /**
         * 수집한 값으로 DTO를 만든다.
         *
         * @return 생성된 DTO
         */
        public ReviewResponseDTO build() {
            return new ReviewResponseDTO(id, title, createdAt);
        }
    }
}
