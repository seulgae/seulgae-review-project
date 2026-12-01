package com.seulgae.review.performance.service.impl;

import com.seulgae.review.performance.dto.request.ReviewPerformanceRequestDTO;
import com.seulgae.review.performance.dto.request.ReviewPerformanceRequestDTO.Assembly;
import com.seulgae.review.performance.dto.request.ReviewPerformanceRequestDTO.Strategy;
import com.seulgae.review.performance.service.ReviewPerformanceResponseAssembler;
import com.seulgae.review.performance.service.ReviewPerformanceService;
import com.seulgae.review.review.mapper.ReviewMapper;
import org.springframework.stereotype.Service;

/**
 * 리뷰 조회와 DTO 조립 방식을 조합하고 두 처리 구간의 시간을 측정한다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 조회 성능 비교 과제 추가
 * @see ReviewPerformanceService
 */
@Service
public class ReviewPerformanceServiceImpl implements ReviewPerformanceService {

    private static final int BASELINE_FETCH_LIMIT = 1_000;
    private final ReviewMapper reviewMapper;

    public ReviewPerformanceServiceImpl(ReviewMapper reviewMapper) {
        this.reviewMapper = reviewMapper;
    }

    /** {@inheritDoc} */
    @Override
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

        // 5. map에서 행마다 빌더로 DTO를 만들고, toList()로 조회 순서를 유지한다.
        var reviews = stream.map(ReviewPerformanceResponseAssembler::toResponse).toList();
        long assemblyNanos = System.nanoTime() - assemblyStart;

        return new Measurement(reviews, rows.size(), assemblyStart - queryStart, assemblyNanos);
    }
}
