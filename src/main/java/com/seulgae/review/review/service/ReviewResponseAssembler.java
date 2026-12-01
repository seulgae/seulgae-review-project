package com.seulgae.review.review.service;

import com.seulgae.review.review.dto.response.ReviewResponseDTO;
import com.seulgae.review.review.mapper.ReviewRow;

/**
 * 리뷰 조회 결과의 한 행을 HTTP 응답 DTO로 조립한다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 응답 조립 공통화
 * @see ReviewResponseDTO
 */
public final class ReviewResponseAssembler {

    private ReviewResponseAssembler() {
    }

    /**
     * 조회 결과를 직접 구현한 빌더로 응답 DTO에 담는다.
     *
     * @param row MyBatis가 조회한 리뷰 행
     * @return 리뷰 응답 DTO
     */
    public static ReviewResponseDTO toResponse(ReviewRow row) {
        return ReviewResponseDTO.builder()
                .id(row.id())
                .title(row.title())
                .createdAt(row.createdAt())
                .build();
    }
}
