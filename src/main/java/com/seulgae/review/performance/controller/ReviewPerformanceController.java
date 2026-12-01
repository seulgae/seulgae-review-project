package com.seulgae.review.performance.controller;

import com.seulgae.review.performance.dto.request.ReviewPerformanceRequestDTO;
import com.seulgae.review.performance.dto.response.ReviewPerformanceResponseDTO;
import com.seulgae.review.performance.service.ReviewPerformanceService;
import com.seulgae.review.global.web.ApiResponseHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

/**
 * 과제에서 두 조회 방식을 실행하고 응답 헤더로 측정값을 제공한다.
 *
 * @author seulgae
 * @version 1.0, Swagger 성능 비교 API 추가
 * @see ReviewPerformanceService
 */
@RestController
public class ReviewPerformanceController {

    private final ReviewPerformanceService reviewPerformanceService;

    public ReviewPerformanceController(ReviewPerformanceService reviewPerformanceService) {
        this.reviewPerformanceService = reviewPerformanceService;
    }

    /**
     * 요청한 조회 방식의 측정 헤더와 최신순 리뷰 목록을 반환한다.
     *
     * @param request DB 조회 방식, 최대 응답 건수, DTO 조립 방식
     * @param response 측정 헤더를 기록할 응답
     * @return 최신순 리뷰 응답 목록
     */
    @GetMapping("/api/v1/assignments/performance/reviews")
    @Operation(summary = "개발 과제용 리뷰 조회 성능 비교")
    @ApiResponse(responseCode = "200", description = "성능 비교 응답", useReturnTypeSchema = true,
            headers = {
                    @Header(name = ApiResponseHeaders.RESPONSE_TIME_MS, description = "서버 전체 처리 시간(ms)",
                            schema = @Schema(type = "number")),
                    @Header(name = "Server-Timing", description = "매퍼 호출과 응답 DTO 조립 시간(ms)",
                            schema = @Schema(type = "string")),
                    @Header(name = "X-Fetched-Rows", description = "DB에서 실제 가져온 행 수",
                            schema = @Schema(type = "integer"))
            })
    public List<ReviewPerformanceResponseDTO> compare(
            @Valid @ModelAttribute @ParameterObject ReviewPerformanceRequestDTO request,
            HttpServletResponse response) {
        // 6. 서비스 측정 결과를 헤더에 넣고 리뷰 목록을 반환한다.
        var measurement = reviewPerformanceService.measure(request);
        response.setHeader("Server-Timing", String.format(Locale.ROOT, "query;dur=%.3f, assembly;dur=%.3f",
                measurement.queryNanos() / 1_000_000.0, measurement.assemblyNanos() / 1_000_000.0));
        response.setIntHeader("X-Fetched-Rows", measurement.fetchedRows());
        // 7. Swagger에서 strategy와 limit을 고정하고 assembly만 바꿔 JSON과 시간을 비교한다.
        return measurement.reviews();
    }
}
