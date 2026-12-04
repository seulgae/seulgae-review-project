package com.seulgae.review.permission.client;

import com.seulgae.review.permission.config.PermissionCacheProperties;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.TreeSet;
import org.springframework.stereotype.Component;

/**
 * 실습용 가짜 외부 권한 API다. 같은 설정과 사용자에게 항상 같은 결과를 돌려준다.
 *
 * @author seulgae
 * @version 1.0, 실습용 외부 권한 API 추가
 * @see PermissionApiClient
 */
@Component
public class FakePermissionApiClient implements PermissionApiClient {

    /** 전체 목록에 없는 코드다. 캐시 조회에서 null로 걸러지는지 확인하는 데 쓴다. */
    public static final String UNKNOWN_CODE = "PERM-UNKNOWN";
    private static final int GROUP_COUNT = 100;

    private final PermissionCacheProperties properties;

    public FakePermissionApiClient(PermissionCacheProperties properties) {
        this.properties = properties;
    }

    /** {@inheritDoc} */
    @Override
    public List<String> fetchUserPermissionCodes(String userId) {
        simulateNetwork();
        int pick = Math.min(properties.userPermissionCount(), properties.totalCount());
        var random = new Random(userId.hashCode());
        var codes = new TreeSet<String>();
        while (codes.size() < pick) {
            codes.add(code(random.nextInt(properties.totalCount()) + 1));
        }
        codes.add(UNKNOWN_CODE);
        return List.copyOf(codes);
    }

    /** {@inheritDoc} */
    @Override
    public List<PermissionItem> fetchAll() {
        simulateNetwork();
        var items = new ArrayList<PermissionItem>(properties.totalCount());
        for (int n = 1; n <= properties.totalCount(); n++) {
            items.add(new PermissionItem(code(n), "권한 " + n,
                    String.format(Locale.ROOT, "GROUP-%03d", n % GROUP_COUNT)));
        }
        return items;
    }

    private static String code(int n) {
        return String.format(Locale.ROOT, "PERM-%07d", n);
    }

    private void simulateNetwork() {
        long millis = properties.apiDelay().toMillis();
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("외부 권한 API 호출이 중단됐습니다.", e);
        }
    }
}
