package com.seulgae.review.review.service;

import com.seulgae.review.review.dto.request.ReviewListRequestDTO;
import com.seulgae.review.review.dto.response.ReviewResponseDTO;
import java.util.List;

/**
 * 리뷰 목록 조회 기능을 정의한다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 서비스 계약 정의
 * @see "None"
 */
public interface ReviewService {

    /**
     * 요청 건수만큼 최근 리뷰를 조회한다.
     *
     * @param request 최대 조회 건수를 포함한 요청
     * @return 최신순 리뷰 목록
     */
    List<ReviewResponseDTO> findRecent(ReviewListRequestDTO request);
}
