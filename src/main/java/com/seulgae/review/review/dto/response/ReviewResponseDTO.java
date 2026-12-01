package com.seulgae.review.review.dto.response;

import java.time.OffsetDateTime;
import lombok.Builder;

/**
 * API와 JSP에 전달하는 리뷰 목록 항목이다.
 *
 * @param id 리뷰 식별자
 * @param title 리뷰 제목
 * @param createdAt 리뷰 생성 시각
 * @author seulgae
 * @version 1.0, 리뷰 목록 응답 DTO 분리
 * @see "None"
 */
@Builder
public record ReviewResponseDTO(long id, String title, OffsetDateTime createdAt) {
}
