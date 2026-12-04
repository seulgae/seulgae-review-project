package com.seulgae.review.permission.mapper;

import com.seulgae.review.permission.client.PermissionItem;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * AS-IS 구조에서 전체 권한 목록을 DB에 적재하고 다시 조회한다.
 *
 * @author seulgae
 * @version 1.0, AS-IS 권한 적재 매퍼 정의
 * @see "None"
 */
@Mapper
public interface PermissionMapper {

    /**
     * 적재해 둔 권한을 모두 지운다.
     *
     * @return 삭제한 행 수
     */
    int deleteAll();

    /**
     * 권한 묶음 하나를 다중 VALUES INSERT로 적재한다.
     *
     * @param items 적재할 권한 묶음
     * @return 적재한 행 수
     */
    int insertAll(@Param("items") List<PermissionItem> items);

    /**
     * 사용자 권한 코드에 해당하는 권한만 코드 순으로 조회한다.
     *
     * @param codes 사용자 권한 코드
     * @return 권한 코드 오름차순 목록
     */
    List<PermissionItem> findByCodes(@Param("codes") List<String> codes);
}
