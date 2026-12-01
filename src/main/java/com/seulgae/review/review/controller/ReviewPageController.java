package com.seulgae.review.review.controller;

import com.seulgae.review.review.dto.request.ReviewListRequestDTO;
import com.seulgae.review.review.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 최근 리뷰 목록을 JSP 화면에 전달하는 MVC 컨트롤러다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 목록 화면 추가
 * @see ReviewService
 */
@Controller
public class ReviewPageController {

    private final ReviewService reviewService;

    public ReviewPageController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * 최근 리뷰를 화면 모델에 담고 목록 JSP를 선택한다.
     *
     * @param model JSP에서 사용할 화면 모델
     * @return 리뷰 목록 뷰 이름
     */
    @GetMapping("/reviews")
    public String showReviews(Model model) {
        var request = ReviewListRequestDTO.builder().build();
        model.addAttribute("reviews", reviewService.findRecent(request));
        return "review/list";
    }
}
