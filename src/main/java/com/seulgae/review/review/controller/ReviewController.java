package com.seulgae.review.review.controller;

import com.seulgae.review.review.dto.ReviewDTO;
import com.seulgae.review.review.service.ReviewService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 최근 리뷰를 JSON으로 제공하는 REST 컨트롤러다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 목록 API 추가
 * @see ReviewService
 */
@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * 최근 리뷰 목록을 반환한다.
     *
     * @return 최신순 리뷰 응답 목록
     */
    @GetMapping
    public List<ReviewDTO> findRecent() {
        return reviewService.findRecent();
    }
}
