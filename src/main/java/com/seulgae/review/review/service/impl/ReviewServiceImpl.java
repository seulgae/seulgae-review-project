package com.seulgae.review.review.service.impl;

import com.seulgae.review.review.dto.ReviewDTO;
import com.seulgae.review.review.mapper.ReviewMapper;
import com.seulgae.review.review.service.ReviewService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 리뷰 조회 범위를 적용하고 MyBatis 매퍼에 조회를 위임한다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 목록 조회 구현
 * @see ReviewService
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    private static final int RECENT_REVIEW_LIMIT = 20;

    private final ReviewMapper reviewMapper;

    public ReviewServiceImpl(ReviewMapper reviewMapper) {
        this.reviewMapper = reviewMapper;
    }

    /** {@inheritDoc} */
    @Override
    public List<ReviewDTO> findRecent() {
        return reviewMapper.findRecent(RECENT_REVIEW_LIMIT);
    }
}
