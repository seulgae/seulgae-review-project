package com.seulgae.review.permission.controller;

import com.seulgae.review.global.web.ApiResponseHeaders;
import com.seulgae.review.permission.dto.request.PermissionLookupRequestDTO;
import com.seulgae.review.permission.dto.response.PermissionResponseDTO;
import com.seulgae.review.permission.service.PermissionCacheService;
import com.seulgae.review.permission.store.PermissionRedisStore.CacheLoadTimeoutException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Redis 권한 캐시 과제: AS-IS와 TO-BE 구조로 사용자 권한을 조회하고 측정값을 헤더로 제공한다.
 *
 * @author seulgae
 * @version 1.0, Redis 권한 캐시 과제 API 추가
 * @see PermissionCacheService
 */
@RestController
@RequestMapping("/api/v1/assignments/redis/permissions")
public class PermissionCacheController {

    private final PermissionCacheService permissionCacheService;

    public PermissionCacheController(PermissionCacheService permissionCacheService) {
        this.permissionCacheService = permissionCacheService;
    }

    /**
     * 로그인 사용자가 볼 수 있는 권한을 요청한 구조로 조회한다.
     *
     * @param request 사용자 식별자와 조회 구조
     * @param response 측정 헤더를 기록할 응답
     * @return 권한 코드 순 권한 목록
     */
    @GetMapping
    @Operation(summary = "개발 과제용 Redis 권한 캐시 AS-IS·TO-BE 비교")
    @ApiResponse(responseCode = "200", description = "사용자 권한", useReturnTypeSchema = true,
            headers = {
                    @Header(name = ApiResponseHeaders.RESPONSE_TIME_MS, description = "서버 전체 처리 시간(ms)",
                            schema = @Schema(type = "number")),
                    @Header(name = "Server-Timing", description = "사용자 API, 전체 목록 API, 적재, 조회 시간(ms)",
                            schema = @Schema(type = "string")),
                    @Header(name = "X-Cache", description = "BYPASS(AS-IS), MISS, WAIT, HIT",
                            schema = @Schema(type = "string")),
                    @Header(name = "X-Loaded-Rows", description = "이 요청에서 적재한 행 수",
                            schema = @Schema(type = "integer"))
            })
    public List<PermissionResponseDTO> lookup(
            @Valid @ModelAttribute @ParameterObject PermissionLookupRequestDTO request,
            HttpServletResponse response) {
        var m = permissionCacheService.lookup(request);
        response.setHeader("Server-Timing", String.format(Locale.ROOT,
                "user-api;dur=%.3f, all-api;dur=%.3f, load;dur=%.3f, lookup;dur=%.3f",
                m.userApiNanos() / 1e6, m.allApiNanos() / 1e6, m.loadNanos() / 1e6, m.lookupNanos() / 1e6));
        response.setHeader("X-Cache", m.cacheStatus().name());
        response.setIntHeader("X-Loaded-Rows", m.loadedRows());
        return m.permissions();
    }

    /**
     * Redis 캐시를 지워 다음 TO-BE 요청이 MISS부터 시작하게 한다.
     */
    @DeleteMapping("/cache")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Redis 권한 캐시 삭제")
    public void evictCache() {
        permissionCacheService.evictCache();
    }

    /**
     * 다른 요청의 캐시 적재를 기다리다 시간이 초과되면 503으로 응답한다.
     *
     * @param e 대기 초과 예외
     * @return 문제 상세
     */
    @ExceptionHandler(CacheLoadTimeoutException.class)
    public ProblemDetail handleLoadTimeout(CacheLoadTimeoutException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }
}
