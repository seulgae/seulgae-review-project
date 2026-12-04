package com.seulgae.review.permission.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 로그인 사용자와 권한 조회 구조(AS-IS·TO-BE)를 받는다.
 *
 * @param userId 로그인 사용자 식별자
 * @param strategy 권한 조회 구조
 * @author seulgae
 * @version 1.0, Redis 권한 캐시 과제 요청 DTO 추가
 * @see "None"
 */
public record PermissionLookupRequestDTO(
        @NotBlank @Size(max = 50) @Schema(description = "로그인 사용자 식별자", example = "user-1")
        String userId,
        @NotNull @Schema(description = "권한 조회 구조")
        Strategy strategy
) {

    /**
     * 과제에서 비교하는 권한 조회 구조다.
     *
     * @author seulgae
     * @version 1.0, AS-IS와 TO-BE 정의
     * @see "None"
     */
    public enum Strategy {
        /** 로그인마다 전체 목록 API → DB 적재 → 조회 */
        AS_IS,
        /** 캐시가 없을 때만 전체 목록 API → Redis Hash 적재, 이후 HMGET */
        TO_BE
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
     * 필드 값을 모아 PermissionLookupRequestDTO를 생성한다.
     *
     * @author seulgae
     * @version 1.0, DTO 빌더 직접 구현
     * @see PermissionLookupRequestDTO
     */
    @Setter
    @Accessors(fluent = true, chain = true)
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Builder {

        private String userId;
        private Strategy strategy;

        /**
         * 수집한 값으로 DTO를 만든다.
         *
         * @return 생성된 DTO
         */
        public PermissionLookupRequestDTO build() {
            return new PermissionLookupRequestDTO(userId, strategy);
        }
    }
}
