package com.seulgae.review.permission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.seulgae.review.permission.client.PermissionApiClient;
import com.seulgae.review.permission.client.PermissionItem;
import com.seulgae.review.permission.dto.request.PermissionLookupRequestDTO;
import com.seulgae.review.permission.dto.request.PermissionLookupRequestDTO.Strategy;
import com.seulgae.review.permission.service.PermissionCacheService.CacheStatus;
import com.seulgae.review.permission.service.impl.PermissionCacheServiceImpl;
import com.seulgae.review.permission.store.PermissionDbStore;
import com.seulgae.review.permission.store.PermissionRedisStore;
import com.seulgae.review.permission.store.PermissionRedisStore.LoadResult;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PermissionCacheServiceImplTest {

    private static final List<String> CODES = List.of("PERM-0000001");
    private static final List<PermissionItem> ITEMS = List.of(new PermissionItem("PERM-0000001", "권한 1", "GROUP-001"));

    private final PermissionApiClient api = mock(PermissionApiClient.class);
    private final PermissionDbStore db = mock(PermissionDbStore.class);
    private final PermissionRedisStore redis = mock(PermissionRedisStore.class);
    private final PermissionCacheServiceImpl service = new PermissionCacheServiceImpl(api, db, redis);

    @BeforeEach
    void setUp() {
        when(api.fetchUserPermissionCodes("user-1")).thenReturn(CODES);
        when(api.fetchAll()).thenReturn(ITEMS);
        when(db.findByCodes(CODES)).thenReturn(ITEMS);
        when(redis.findByCodes(CODES)).thenReturn(ITEMS);
    }

    @Test
    void AS_IS는_요청마다_전체_목록을_DB에_다시_적재한다() {
        var m = service.lookup(request(Strategy.AS_IS));

        verify(db).replaceAll(ITEMS);
        verify(redis, never()).exists();
        assertThat(m.cacheStatus()).isEqualTo(CacheStatus.BYPASS);
        assertThat(m.loadedRows()).isEqualTo(1);
        assertThat(m.permissions()).extracting("permCode").containsExactly("PERM-0000001");
    }

    @Test
    void TO_BE는_캐시가_있으면_전체_목록_API를_부르지_않는다() {
        when(redis.exists()).thenReturn(true);

        var m = service.lookup(request(Strategy.TO_BE));

        verify(api, never()).fetchAll();
        verify(redis, never()).loadIfAbsent(any());
        assertThat(m.cacheStatus()).isEqualTo(CacheStatus.HIT);
        assertThat(m.permissions()).hasSize(1);
    }

    @Test
    void TO_BE는_캐시가_없으면_적재한_뒤_조회한다() {
        when(redis.exists()).thenReturn(false);
        when(redis.loadIfAbsent(any())).thenReturn(new LoadResult(true, 1, 10, 20, 0));

        var m = service.lookup(request(Strategy.TO_BE));

        assertThat(m.cacheStatus()).isEqualTo(CacheStatus.MISS);
        assertThat(m.loadedRows()).isEqualTo(1);
        verify(db, never()).replaceAll(any());
    }

    private static PermissionLookupRequestDTO request(Strategy strategy) {
        return PermissionLookupRequestDTO.builder().userId("user-1").strategy(strategy).build();
    }
}
