package com.seulgae.review.performance.service;

import com.seulgae.review.performance.dto.request.ReviewPerformanceRequestDTO;
import com.seulgae.review.performance.dto.response.ReviewPerformanceResponseDTO;
import java.util.List;

/**
 * 리뷰 조회 방식과 DTO 조립 방식을 조합해 처리 구간별 시간을 측정하는 기능을 정의한다.
 *
 * @author seulgae
 * @version 1.0, 성능 과제 서비스 계약 분리
 * @see "None"
 */
public interface ReviewPerformanceService {

    /**
     * 요청에 따라 DB 조회 상한과 스트림 실행 방식을 선택해 측정한다.
     *
     * @param request 조회 방식, 최대 응답 건수, DTO 조립 방식
     * @return 리뷰 응답과 두 처리 구간의 경과 시간
     */
    Measurement measure(ReviewPerformanceRequestDTO request);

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
    record Measurement(List<ReviewPerformanceResponseDTO> reviews, int fetchedRows,
                       long queryNanos, long assemblyNanos) {
    }
}
