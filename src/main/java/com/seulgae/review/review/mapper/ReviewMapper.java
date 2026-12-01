package com.seulgae.review.review.mapper;

import com.seulgae.review.review.dto.ReviewDTO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis XML의 리뷰 조회 SQL을 호출하는 인터페이스다.
 *
 * @author seulgae
 * @version 1.0, 리뷰 조회 매퍼 정의
 * @see "None"
 */
@Mapper
public interface ReviewMapper {

    /**
     * 최근 등록된 리뷰를 조회한다.
     *
     * @param limit 최대 조회 건수
     * @return 식별자 내림차순 리뷰 목록
     */
    List<ReviewDTO> findRecent(@Param("limit") int limit);
}
