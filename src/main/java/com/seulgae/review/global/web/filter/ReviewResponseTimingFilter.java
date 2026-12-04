package com.seulgae.review.global.web.filter;

import com.seulgae.review.global.web.ApiResponseHeaders;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

/**
 * 리뷰 목록 API에서 JSON 생성까지 걸린 서버 처리 시간을 응답 헤더로 제공한다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 API 서버 처리 시간 측정
 * @see ApiResponseHeaders
 */
@Component
public class ReviewResponseTimingFilter extends OncePerRequestFilter {

    private static final Set<String> MEASURED_PATHS = Set.of(
            "/api/v1/reviews",
            "/api/v1/assignments/performance/reviews",
            "/api/v1/assignments/redis/permissions");

    /**
     * 리뷰 목록과 개발 과제 GET 요청에만 시간 측정을 적용한다.
     *
     * @param request 수신한 HTTP 요청
     * @return 측정 대상에서 제외할 요청이면 true
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        return !"GET".equals(request.getMethod()) || !MEASURED_PATHS.contains(uri.substring(contextPath.length()));
    }

    /**
     * 응답 본문을 보내기 전에 처리 시간을 밀리초로 기록한다.
     *
     * @param request 수신한 HTTP 요청
     * @param response 클라이언트에 보낼 HTTP 응답
     * @param filterChain 나머지 요청 처리 체인
     * @throws ServletException 요청 처리에 실패한 경우
     * @throws IOException 응답 본문을 보내지 못한 경우
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long start = System.nanoTime();
        var bufferedResponse = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(request, bufferedResponse);
        double elapsedMillis = (System.nanoTime() - start) / 1_000_000.0;
        bufferedResponse.setHeader(ApiResponseHeaders.RESPONSE_TIME_MS, String.format(Locale.ROOT, "%.3f", elapsedMillis));
        bufferedResponse.copyBodyToResponse();
    }
}
