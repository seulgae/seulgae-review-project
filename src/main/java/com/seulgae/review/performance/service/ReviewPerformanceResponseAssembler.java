package com.seulgae.review.performance.service;

import com.seulgae.review.performance.dto.response.ReviewPerformanceResponseDTO;
import com.seulgae.review.review.mapper.ReviewRow;

/**
 * 5-1. 리뷰 조회 결과의 한 행을 과제 응답 DTO로 조립한다.
 * 행마다 builder()를 호출하므로 병렬 스트림에서도 각 작업은 자기 빌더만 사용한다.
 *
 * @author seulgae
 * @version 1.0, 과제 응답 조립 분리
 * @see ReviewPerformanceResponseDTO
 */
public final class ReviewPerformanceResponseAssembler {

    private ReviewPerformanceResponseAssembler() {
    }

    /**
     * 조회 결과를 직접 구현한 빌더로 과제 응답 DTO에 담는다.
     *
     * @param row MyBatis가 이미 조회한 리뷰 행
     * @return 해당 행으로 생성한 과제 응답 DTO
     */
    public static ReviewPerformanceResponseDTO toResponse(ReviewRow row) {
        return ReviewPerformanceResponseDTO.builder()
                .id(row.id())
                .title(row.title())
                .createdAt(row.createdAt())
                .build();
    }
}
