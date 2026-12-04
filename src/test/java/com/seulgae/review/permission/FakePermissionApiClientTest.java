package com.seulgae.review.permission;

import static org.assertj.core.api.Assertions.assertThat;

import com.seulgae.review.permission.client.FakePermissionApiClient;
import com.seulgae.review.permission.config.PermissionCacheProperties;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class FakePermissionApiClientTest {

    private final FakePermissionApiClient client = new FakePermissionApiClient(new PermissionCacheProperties(
            1_000, 20, Duration.ZERO, "test", Duration.ofHours(12), 100, 50, Duration.ofMinutes(5),
            Duration.ofSeconds(30)));

    @Test
    void 같은_사용자는_항상_같은_정렬된_권한_코드를_받는다() {
        var first = client.fetchUserPermissionCodes("user-1");

        assertThat(first).isEqualTo(client.fetchUserPermissionCodes("user-1"))
                .hasSize(21)
                .isSorted()
                .contains(FakePermissionApiClient.UNKNOWN_CODE);
    }

    @Test
    void 전체_목록은_설정한_건수이고_사용자_코드를_모두_포함한다() {
        var all = client.fetchAll();
        var codes = all.stream().map(item -> item.permCode()).toList();

        assertThat(all).hasSize(1_000);
        assertThat(codes).containsAll(client.fetchUserPermissionCodes("user-1").stream()
                .filter(code -> !code.equals(FakePermissionApiClient.UNKNOWN_CODE)).toList());
    }
}
