# seulgae-review-project

면접 대비 기술 복습용 Spring 프로젝트입니다. 첫 샘플은 PostgreSQL에 저장된 최근 리뷰를 JSP 화면(`/reviews`)과 JSON API(`/api/v1/reviews`)로 제공합니다.

- Java 17, Maven, Spring Boot 4.1.3
- MyBatis 4.1.0, PostgreSQL JDBC, Spring Data Redis(Lettuce)
- 오디세이와 같은 기능별 패키지 구조에 MyBatis XML 매퍼를 연결했습니다.

| 경로 | 역할 |
| --- | --- |
| `src/main/java/com/seulgae/review` | Spring Boot 진입점 |
| `review/controller` | HTTP 요청과 응답 처리 |
| `review/service`, `review/service/impl` | 조회 기능 계약과 구현 |
| `performance/service`, `performance/service/impl` | 성능 과제 계약, 빌더 조립기, 순차·병렬 조립 구현 |
| `review/mapper` | MyBatis 매퍼 인터페이스 |
| `review/dto` | 조회 결과와 JSON 응답 |
| `src/main/webapp/WEB-INF/views/review/list.jsp` | 리뷰 목록 JSP |
| `src/main/resources/mapper` | MyBatis SQL |
| `deploy/dev/create-sample-table.sql` | 샘플 테이블 및 데이터 수동 생성 |
| `permission` | Redis 권한 캐시 과제(AS-IS DB 적재, TO-BE Redis Hash 캐시) |
| `deploy/dev/create-permission-table.sql` | 권한 캐시 과제 AS-IS 적재 테이블 수동 생성 |

DB 생성 및 접속은 [개발 서버 연결 가이드](docs/dev-server-setup.md)를 따르세요. DB 없이 빌드할 수 있습니다.

```powershell
mvn clean verify
```

JSP가 포함된 WAR는 `java -jar target/seulgae-review-project-0.0.1-SNAPSHOT.war`로 실행할 수 있습니다. 실행 전 개발 DB 환경변수를 설정하세요.

## 개발 과제 실습 · 리뷰 조회 성능 비교

[과제 코드](src/main/java/com/seulgae/review/performance)는 같은 리뷰 목록을 두 방식으로 조회합니다. 기존 리뷰 API와 같은 MyBatis 매퍼, SQL, 정렬을 사용합니다. 과제 응답은 전용 DTO의 직접 구현한 빌더로 조립합니다.

| 전략 | DB에서 조회 | API 응답 |
| --- | --- | --- |
| `BASELINE` | 최신 리뷰를 최대 1,000행 조회 | Java에서 앞의 `limit`행 선택 |
| `OPTIMIZED` | 같은 SQL에서 상한을 `limit`으로 제한 | 조회한 행을 그대로 응답 |

`limit`은 1~100이고 기본값은 20입니다. 요청은 컨트롤러에서 검증하고, 서비스가 매퍼 호출의 조회 상한을 결정합니다. 양쪽은 같은 행 조립 코드를 거치므로 데이터가 고정돼 있으면 응답 JSON이 동일합니다. 전체 시간 헤더를 기록하는 필터는 `global.web.filter`에 있습니다.

### Swagger에서 두 번 직접 호출

[Swagger UI](http://localhost:8081/swagger-ui.html)의 `GET /api/v1/assignments/performance/reviews`에서 **Try it out**을 누르고 `limit=20`으로 고정한 뒤 `BASELINE`과 `OPTIMIZED`를 각각 실행합니다. **Response headers**에서 아래 값을 확인합니다.

| 헤더 | 측정 구간 |
| --- | --- |
| `X-Fetched-Rows` | 실제 MyBatis 조회 결과 행 수 |
| `Server-Timing: query;dur=...` | 매퍼 호출부터 결과 매핑까지(ms). JDBC 연결 대기와 DB 통신 포함 |
| `Server-Timing: assembly;dur=...` | Java에서 행을 선택하고 DTO를 만드는 시간(ms) |
| `X-Response-Time-Ms` | 필터 진입부터 JSON 생성까지의 서버 처리 시간(ms). 클라이언트로 전송하는 시간 제외 |

### 평균·p95와 응답 비교

측정 중에는 데이터와 요청 건수를 고정합니다. 리뷰가 요청 건수보다 적으면 두 전략의 조회 행 수가 같아질 수 있습니다. 별도 실습 DB에서 샘플 테이블을 만든 뒤 충분한 테스트 데이터를 넣을 수 있습니다. 아래 예시는 그 실습 DB에서 `SET ROLE review_owner`가 가능한 세션으로 실행합니다.

```sql
BEGIN;
SET LOCAL ROLE review_owner;

INSERT INTO review.tb_review (title)
SELECT '성능 실습 리뷰 ' || n
FROM generate_series(1, 1200) AS sample(n);

COMMIT;
```

같은 앱 인스턴스를 실행해 둔 상태에서 PowerShell 7로 반복 측정합니다. 기본값은 전략당 워밍업 5회, 집계 대상 30회입니다. 두 전략의 호출 순서를 교대로 바꾸고, 매 요청 쌍의 JSON이 다르면 집계를 중단합니다.

```powershell
.\scripts\measure-review-performance.ps1 -Limit 20 -Warmup 5 -Runs 30 |
    Format-Table -AutoSize
```

제출할 때는 조회·DTO 조립·서버 전체의 평균과 p95, 조회 행 수, JSON 일치 여부를 표에 옮깁니다. p95는 측정값을 작은 순으로 정렬한 뒤 `ceil(건수 × 0.95)`번째 값입니다. 결과는 **줄어든 조회 행 수 → 시간 차이 → 다음에 확인할 후보** 순서로 세 줄 이내로 정리합니다. 개선 효과가 작다면 데이터 건수, 연결 대기, 캐시 상태를 함께 기록합니다.

### 순차·병렬 DTO 조립 비교

Swagger에서 `strategy=OPTIMIZED`, `limit=100`을 고정하고 `assembly=SEQUENTIAL`과 `assembly=PARALLEL`을 각각 실행합니다. `assembly`를 생략하면 `SEQUENTIAL`입니다. [과제 요청 DTO](src/main/java/com/seulgae/review/performance/dto/request/ReviewPerformanceRequestDTO.java)가 세 옵션을 받고, [과제 응답 DTO](src/main/java/com/seulgae/review/performance/dto/response/ReviewPerformanceResponseDTO.java)는 각 행을 변환할 때 빌더의 직접 구현한 `build()`로 생성됩니다. 빌더의 필드 설정 메서드와 기본 생성자는 Lombok으로 생성합니다.

서비스는 MyBatis 조회를 먼저 끝냅니다. 메모리에서 같은 범위의 행을 고른 다음 `stream()` 또는 `parallelStream()`으로 변환합니다. 작업마다 새 빌더를 사용하므로 스레드 사이에 빌더나 결과 리스트를 공유하지 않습니다. 리스트에서 시작한 순서가 `toList()`까지 유지되므로 JSON의 리뷰 순서도 같습니다. 병렬 스트림은 기본적으로 JVM 공용 ForkJoinPool을 사용하며, 이 실습에서는 DB 조회를 워커에 넘기지 않습니다.

```powershell
.\scripts\measure-review-performance.ps1 -Comparison Assembly -Limit 100 -Warmup 5 -Runs 30 |
    Format-Table -AutoSize
```

`-Comparison Query`는 DTO 조립을 순차로 고정하고 조회량을 비교합니다. `-Comparison Assembly`는 SQL 조회 상한을 고정하고 DTO 조립만 바꿉니다. 병렬 비교에서는 `AverageFetchedRows`가 같은지 먼저 확인하고, `AssemblyMs`의 평균·p95를 중심으로 봅니다. 변환 비용이 작은 경우 분할, 작업 예약, 결과 결합 비용 때문에 병렬 조립이 더 느릴 수 있습니다.

## 개발 과제 실습 · Redis 권한 캐시(AS-IS → TO-BE)

[과제 코드](src/main/java/com/seulgae/review/permission)는 로그인 사용자의 권한을 두 구조로 조회합니다. 외부 OAuth 권한 API는 [가짜 클라이언트](src/main/java/com/seulgae/review/permission/client/FakePermissionApiClient.java)가 대신합니다. 같은 사용자에게 항상 같은 권한 코드 50개와 전체 목록에 없는 코드 `PERM-UNKNOWN` 하나를 돌려줍니다.

```text
AS-IS  로그인마다  사용자 권한 API → 전체 목록 API(10만 건) → DB 전체 재적재 → IN 조회
TO-BE  로그인마다  사용자 권한 API → Redis 캐시 확인
                       ├─ 있음 → HMGET(권한 코드 500개씩)
                       └─ 없음 → SETNX 락을 잡은 한 요청만 전체 목록 API → 임시 키에 HSET(1,000건씩)
                                 → EXPIRE 12h → RENAME으로 교체 → HMGET
```

| 항목 | AS-IS | TO-BE |
| --- | --- | --- |
| 저장소 | `review.tb_permission` (PostgreSQL) | `review:assignment:permissions` Hash (Redis) |
| 전체 목록 API 호출 | 요청마다 | 캐시가 없을 때 한 번 |
| 적재 | 한 트랜잭션에서 DELETE 후 1,000건씩 INSERT | 임시 키에 1,000건씩 HSET 후 RENAME |
| 조회 | `WHERE perm_code IN (...)` | `HMGET` |
| 만료 | 없음(다음 요청이 덮어씀) | TTL 12시간 |
| 동시 적재 | 요청마다 재적재가 겹침 | 락을 못 잡은 요청은 캐시가 생길 때까지 대기(`WAIT`) |

### 준비

1. review DB에서 [권한 테이블 SQL](deploy/dev/create-permission-table.sql)을 한 번 실행합니다. 샘플 테이블처럼 `SET ROLE review_owner`가 가능한 세션이 필요합니다.
2. 개발 서버 Redis는 `default` 사용자를 끄고 ACL 사용자로만 접속합니다. 앱은 `review:*` 키만 다룰 수 있는 `review_app` 사용자를 씁니다. 서버의 `/opt/seulgae-lab/infra/redis/users.acl`에 아래 한 줄을 추가하고, `redis_admin`으로 `ACL LOAD`를 실행합니다. `#` 뒤에는 비밀번호의 SHA-256 해시를 넣습니다.

```text
user review_app on #<sha256> ~review:* resetchannels -@all +@read +@write +@keyspace +@scripting +@connection +info -@dangerous
```

   `+info`는 actuator의 Redis 상태 확인에 필요합니다. 이 권한이 없으면 과제 API는 동작해도 `/actuator/health`가 `DOWN`이 됩니다.
3. Redis 비밀번호를 비밀번호 파일로 만듭니다. 실행 구성 **ReviewApplication (DEV)**는 `REDIS_HOST=192.168.250.10`, `REDIS_USERNAME=review_app`을 이미 지정하고, `.review-secrets/REDIS_PASSWORD`를 읽습니다. 비밀번호 파일 끝에 줄바꿈이 있으면 인증에 실패하므로 `-NoNewline`을 꼭 붙입니다.

```powershell
$redisPassword = Read-Host 'redis password' -MaskInput
Set-Content -LiteralPath .review-secrets/REDIS_PASSWORD -Value $redisPassword -Encoding utf8 -NoNewline
Remove-Variable redisPassword
```

공유 Redis라서 과제 키는 모두 `review:assignment:permissions`로 시작합니다. 다른 DB 번호를 쓰려면 `REDIS_DATABASE`, 전체 건수는 `PERMISSION_TOTAL_COUNT`, 외부 API 지연은 `PERMISSION_API_DELAY`(예: `300ms`)로 바꿉니다.

### Swagger에서 비교

[Swagger UI](http://localhost:8081/swagger-ui.html)의 `GET /api/v1/assignments/redis/permissions`에서 `userId=user-1`로 고정하고 아래 순서로 실행합니다.

1. `DELETE /api/v1/assignments/redis/permissions/cache`로 캐시를 비웁니다.
2. `strategy=AS_IS`: 매번 `X-Cache: BYPASS`, `X-Loaded-Rows: 100000`
3. `strategy=TO_BE` 첫 호출: `X-Cache: MISS`, `X-Loaded-Rows: 100000`
4. `strategy=TO_BE` 두 번째 호출부터: `X-Cache: HIT`, `X-Loaded-Rows: 0`

세 경우 모두 응답 JSON은 권한 코드 순으로 같아야 합니다. `PERM-UNKNOWN`은 어느 쪽에서도 빠집니다.

| 헤더 | 측정 구간 |
| --- | --- |
| `Server-Timing: user-api` | 사용자 권한 API |
| `Server-Timing: all-api` | 전체 권한 목록 API. HIT이면 0 |
| `Server-Timing: load` | DB 재적재, Redis 적재, 또는 다른 요청의 적재 대기 |
| `Server-Timing: lookup` | 권한 코드로 조회(IN 또는 HMGET) |
| `X-Response-Time-Ms` | 서버 전체 처리 시간 |

Redis에 들어간 값은 `redis-cli`로 확인할 수 있습니다.

```bash
redis-cli -a "$REDIS_PASSWORD" --no-auth-warning TTL review:assignment:permissions
redis-cli -a "$REDIS_PASSWORD" --no-auth-warning HLEN review:assignment:permissions
redis-cli -a "$REDIS_PASSWORD" --no-auth-warning HGET review:assignment:permissions PERM-0000001
```

결과는 **AS-IS 평균 → TO-BE MISS → TO-BE HIT** 순서로 정리합니다. MISS가 AS-IS보다 느리지 않은지, HIT에서 `all-api`와 `load`가 0인지 확인합니다. 남은 한계는 만료 직후 첫 사용자가 적재를 기다리는 점과 HSET을 묶음마다 왕복하는 점입니다. 다음 후보는 만료 전 배치 재적재와 파이프라이닝입니다.

