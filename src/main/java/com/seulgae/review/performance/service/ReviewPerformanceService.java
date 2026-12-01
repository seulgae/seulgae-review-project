package com.seulgae.review.performance.service;

import com.seulgae.review.performance.dto.request.ReviewPerformanceRequestDTO;
import com.seulgae.review.performance.dto.request.ReviewPerformanceRequestDTO.Assembly;
import com.seulgae.review.performance.dto.request.ReviewPerformanceRequestDTO.Strategy;
import com.seulgae.review.performance.dto.response.ReviewPerformanceResponseDTO;
import com.seulgae.review.review.mapper.ReviewMapper;
import com.seulgae.review.review.mapper.ReviewRow;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 리뷰 조회와 DTO 조립 방식을 조합하고 두 처리 구간의 시간을 측정한다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 조회 성능 비교 과제 추가
 * @see ReviewMapper
 */
@Service
public class ReviewPerformanceService {

    private static final int BASELINE_FETCH_LIMIT = 1_000;
    private final ReviewMapper reviewMapper;

    public ReviewPerformanceService(ReviewMapper reviewMapper) {
        this.reviewMapper = reviewMapper;
    }

    /**
     * 요청에 따라 DB 조회 상한과 스트림 실행 방식을 선택한다.
     *
     * @param request 조회 방식, 최대 응답 건수, DTO 조립 방식
     * @return 리뷰 응답과 두 처리 구간의 경과 시간
     */
    public Measurement measure(ReviewPerformanceRequestDTO request) {
        int fetchLimit = request.strategy() == Strategy.BASELINE ? BASELINE_FETCH_LIMIT : request.limit();

        // 3. DB 조회를 먼저 끝내고 JDBC 통신과 MyBatis 매핑까지 시간을 잰다.
        long queryStart = System.nanoTime();
        var rows = reviewMapper.findRecent(fetchLimit);
        long assemblyStart = System.nanoTime();

        // 4. 같은 범위의 행을 고른 뒤 stream() 또는 parallelStream()을 선택한다.
        var selectedRows = rows.subList(0, Math.min(request.limit(), rows.size()));
        var stream = request.assembly() == Assembly.PARALLEL
                ? selectedRows.parallelStream()
                : selectedRows.stream();

        // 5. map에서 행마다 DTO를 만들고, toList()로 조회 순서를 유지한다.
        var reviews = stream.map(ReviewPerformanceService::buildResponse).toList();
        long assemblyNanos = System.nanoTime() - assemblyStart;

        return new Measurement(reviews, rows.size(), assemblyStart - queryStart, assemblyNanos);
    }

    /**
     * 5-1. 행마다 builder()를 호출하고 필드 값을 채운 뒤 build()로 DTO를 완성한다.
     * 병렬 작업에서도 각 행은 자기 빌더만 사용한다.
     *
     * @param row MyBatis가 이미 조회한 리뷰 행
     * @return 해당 행으로 생성한 과제 응답 DTO
     */
    private static ReviewPerformanceResponseDTO buildResponse(ReviewRow row) {
        return ReviewPerformanceResponseDTO.builder()
                .id(row.id())
                .title(row.title())
                .createdAt(row.createdAt())
                .build();
    }

    /**
     * 응답 목록과 한 번의 요청에서 측정한 내부 처리 시간을 담는다.
     *
     * @param reviews 동일한 정렬로 조립한 리뷰 응답
     * @param fetchedRows JDBC로 가져온 행 수
     * @param queryNanos 매퍼 호출 소요 시간
     * @param assemblyNanos 응답 DTO 조립 소요 시간
     * @author seulgae
     * @version 1.0, 성능 비교 측정 결과 정의
     * @see ReviewPerformanceService
     */
    public record Measurement(List<ReviewPerformanceResponseDTO> reviews, int fetchedRows,
                              long queryNanos, long assemblyNanos) {
    }
}
