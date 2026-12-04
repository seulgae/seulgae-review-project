package com.seulgae.review.permission.client;

import java.util.List;

/**
 * 다른 파트가 관리하는 OAuth 서버의 권한 API를 호출한다.
 *
 * @author seulgae
 * @version 1.0, 외부 권한 API 계약 정의
 * @see FakePermissionApiClient
 */
public interface PermissionApiClient {

    /**
     * 사용자 권한 API: 로그인 사용자가 가진 권한 코드만 받는다.
     *
     * @param userId 로그인 사용자 식별자
     * @return 권한 코드 오름차순 목록
     */
    List<String> fetchUserPermissionCodes(String userId);

    /**
     * 전체 권한 목록 API: 조건 없이 전체 권한을 받는다.
     *
     * @return 전체 권한 목록
     */
    List<PermissionItem> fetchAll();
}
