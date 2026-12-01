package com.seulgae.review.global.web;

/**
 * HTTP 응답과 OpenAPI 문서에서 공유하는 헤더 이름을 정의한다.
 *
 * @author seulgae
 * @version 1.0, 응답 시간 헤더 계약 분리
 * @see "None"
 */
public final class ApiResponseHeaders {

    public static final String RESPONSE_TIME_MS = "X-Response-Time-Ms";

    private ApiResponseHeaders() {
    }
}
