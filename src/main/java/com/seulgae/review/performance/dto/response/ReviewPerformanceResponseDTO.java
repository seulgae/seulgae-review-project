package com.seulgae.review.performance.dto.response;

import java.time.OffsetDateTime;
import lombok.Builder;

/**
 * 순차 또는 병렬 스트림에서 행마다 빌더로 생성하는 과제 응답 DTO다.
 *
 * @param id 리뷰 식별자
 * @param title 리뷰 제목
 * @param createdAt 리뷰 생성 시각
 * @author seulgae
 * @version 1.0, 성능 과제 전용 응답 DTO 추가
 * @see "None"
 */
@Builder
public record ReviewPerformanceResponseDTO(long id, String title, OffsetDateTime createdAt) {
}
