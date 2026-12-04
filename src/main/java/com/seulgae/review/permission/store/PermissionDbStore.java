package com.seulgae.review.permission.store;

import com.seulgae.review.permission.client.PermissionItem;
import com.seulgae.review.permission.config.PermissionCacheProperties;
import com.seulgae.review.permission.mapper.PermissionMapper;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * AS-IS: 로그인마다 전체 권한 목록을 DB에 다시 적재하고 조회한다.
 *
 * @author seulgae
 * @version 1.0, AS-IS DB 적재 구조 구현
 * @see PermissionMapper
 */
@Component
public class PermissionDbStore {

    private final PermissionMapper permissionMapper;
    private final PermissionCacheProperties properties;

    public PermissionDbStore(PermissionMapper permissionMapper, PermissionCacheProperties properties) {
        this.permissionMapper = permissionMapper;
        this.properties = properties;
    }

    /**
     * 기존 행을 지우고 전체 목록을 묶음 단위로 INSERT한다. 한 트랜잭션이라 중간 상태는 다른 요청에 보이지 않는다.
     *
     * @param items 외부 API에서 받은 전체 권한 목록
     */
    @Transactional
    public void replaceAll(List<PermissionItem> items) {
        permissionMapper.deleteAll();
        int chunk = properties.loadChunkSize();
        for (int from = 0; from < items.size(); from += chunk) {
            permissionMapper.insertAll(items.subList(from, Math.min(from + chunk, items.size())));
        }
    }

    /**
     * 사용자 권한 코드로 적재된 권한을 조회한다.
     *
     * @param codes 사용자 권한 코드
     * @return 전체 목록에 있는 권한만 코드 순으로
     */
    public List<PermissionItem> findByCodes(List<String> codes) {
        return codes.isEmpty() ? List.of() : permissionMapper.findByCodes(codes);
    }
}
