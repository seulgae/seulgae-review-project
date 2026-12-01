package com.seulgae.review.review.dto;

import java.time.OffsetDateTime;

/**
 * 리뷰 목록의 한 항목을 나타낸다.
 *
 * @param id 리뷰 식별자
 * @param title 리뷰 제목
 * @param createdAt 리뷰 생성 시각
 *
 * @author seulgae
 * @version 1.0, 리뷰 조회 응답 정의
 * @see "None"
 */
public record ReviewDTO(long id, String title, OffsetDateTime createdAt) {
}
