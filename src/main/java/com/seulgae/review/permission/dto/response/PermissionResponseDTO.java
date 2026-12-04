package com.seulgae.review.permission.dto.response;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 로그인 사용자가 볼 수 있는 권한 한 건이다.
 *
 * @param permCode 권한 코드
 * @param name 권한 이름
 * @param groupCode 청구 그룹 코드
 * @author seulgae
 * @version 1.0, Redis 권한 캐시 과제 응답 DTO 추가
 * @see "None"
 */
public record PermissionResponseDTO(String permCode, String name, String groupCode) {

    /**
     * DTO 생성에 사용할 새 빌더를 반환한다.
     *
     * @return 필드 값을 담을 빌더
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 필드 값을 모아 PermissionResponseDTO를 생성한다.
     *
     * @author seulgae
     * @version 1.0, DTO 빌더 직접 구현
     * @see PermissionResponseDTO
     */
    @Setter
    @Accessors(fluent = true, chain = true)
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Builder {

        private String permCode;
        private String name;
        private String groupCode;

        /**
         * 수집한 값으로 DTO를 만든다.
         *
         * @return 생성된 DTO
         */
        public PermissionResponseDTO build() {
            return new PermissionResponseDTO(permCode, name, groupCode);
        }
    }
}
