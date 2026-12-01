package com.seulgae.review.review.service;

import com.seulgae.review.review.dto.ReviewDTO;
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
     * 최근 리뷰를 최대 20건 조회한다.
     *
     * @return 최신순 리뷰 목록
     */
    List<ReviewDTO> findRecent();
}
