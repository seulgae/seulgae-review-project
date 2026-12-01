package com.seulgae.review.review.controller;

import com.seulgae.review.global.web.ApiResponseHeaders;
import com.seulgae.review.review.dto.request.ReviewListRequestDTO;
import com.seulgae.review.review.dto.response.ReviewResponseDTO;
import com.seulgae.review.review.service.ReviewService;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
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
     * @param request 최대 조회 건수를 포함한 요청
     * @return 최신순 리뷰 응답 목록
     */
    @GetMapping
    @ApiResponse(responseCode = "200", description = "리뷰 목록 조회 성공", useReturnTypeSchema = true,
            headers = @Header(name = ApiResponseHeaders.RESPONSE_TIME_MS,
                    description = "JSON 생성까지 걸린 서버 처리 시간(ms)",
                    schema = @Schema(type = "number", format = "double")))
    public List<ReviewResponseDTO> findRecent(@Valid @ModelAttribute @ParameterObject ReviewListRequestDTO request) {
        return reviewService.findRecent(request);
    }
}
