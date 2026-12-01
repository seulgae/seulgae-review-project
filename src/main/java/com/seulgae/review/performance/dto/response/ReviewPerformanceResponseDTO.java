package com.seulgae.review.performance.dto.response;

import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 2. 응답 DTO에 두 조립 방식이 공통으로 반환할 필드를 정의한다.
 *
 * @param id 리뷰 식별자
 * @param title 리뷰 제목
 * @param createdAt 리뷰 생성 시각
 * @author seulgae
 * @version 1.0, 성능 과제 전용 응답 DTO 추가
 * @see "None"
 */
public record ReviewPerformanceResponseDTO(long id, String title, OffsetDateTime createdAt) {

    /**
     * 2-1. 호출할 때마다 필드 값을 모을 새 빌더를 반환한다.
     *
     * @return 필드 값을 담을 빌더
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 2-2. 응답 필드와 같은 타입의 변수를 빌더에 둔다.
     * Lombok이 필드 설정 메서드를 만들고, 각 메서드는 같은 빌더를 반환한다.
     *
     * @author seulgae
     * @version 1.0, DTO 빌더 직접 구현
     * @see ReviewPerformanceResponseDTO
     */
    @Setter
    @Accessors(fluent = true, chain = true)
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Builder {

        private long id;
        private String title;
        private OffsetDateTime createdAt;

        /**
         * 2-3. build()에서 모은 값을 record 생성자에 전달해 DTO를 완성한다.
         *
         * @return 생성된 DTO
         */
        public ReviewPerformanceResponseDTO build() {
            return new ReviewPerformanceResponseDTO(id, title, createdAt);
        }
    }
}
