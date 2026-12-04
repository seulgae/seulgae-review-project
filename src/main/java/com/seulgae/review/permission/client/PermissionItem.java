package com.seulgae.review.permission.client;

/**
 * 외부 권한 API가 돌려주는 권한 한 건이다. DB 행과 Redis Hash 값도 같은 모양을 쓴다.
 *
 * @param permCode 권한 코드(Redis Hash 필드)
 * @param name 권한 이름
 * @param groupCode 권한이 속한 청구 그룹 코드
 * @author seulgae
 * @version 1.0, 권한 항목 정의
 * @see PermissionApiClient
 */
public record PermissionItem(String permCode, String name, String groupCode) {
}
