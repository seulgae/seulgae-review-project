package com.seulgae.review;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 리뷰 API와 PostgreSQL 연동을 시작하는 Spring Boot 진입점이다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 프로젝트 초기 구성
 * @see "None"
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class ReviewApplication {

    /**
     * 리뷰 애플리케이션을 실행한다.
     *
     * @param args Spring Boot 실행 인자
     */
    public static void main(String[] args) {
        SpringApplication.run(ReviewApplication.class, args);
    }
}
