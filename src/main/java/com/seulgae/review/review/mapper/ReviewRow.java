package com.seulgae.review.review.mapper;

import java.time.OffsetDateTime;

/**
 * MyBatis가 조회한 리뷰 테이블의 한 행을 담는다.
 *
 * @param id 리뷰 식별자
 * @param title 리뷰 제목
 * @param createdAt 리뷰 생성 시각
 * @author seulgae
 * @version 1.0, 리뷰 조회 결과 매핑 정의
 * @see ReviewMapper
 */
public record ReviewRow(long id, String title, OffsetDateTime createdAt) {
}
