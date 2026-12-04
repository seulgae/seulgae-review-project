package com.seulgae.review.permission.service;

import com.seulgae.review.permission.client.PermissionItem;
import com.seulgae.review.permission.dto.response.PermissionResponseDTO;

/**
 * 권한 항목을 HTTP 응답 DTO로 조립한다.
 *
 * @author seulgae
 * @version 1.0, 권한 응답 조립 추가
 * @see PermissionResponseDTO
 */
public final class PermissionResponseAssembler {

    private PermissionResponseAssembler() {
    }

    /**
     * 권한 항목을 직접 구현한 빌더로 응답 DTO에 담는다.
     *
     * @param item DB 또는 Redis에서 꺼낸 권한
     * @return 권한 응답 DTO
     */
    public static PermissionResponseDTO toResponse(PermissionItem item) {
        return PermissionResponseDTO.builder()
                .permCode(item.permCode())
                .name(item.name())
                .groupCode(item.groupCode())
                .build();
    }
}
