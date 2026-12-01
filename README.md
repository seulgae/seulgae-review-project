# seulgae-review-project

면접 대비 기술 복습용 Spring 프로젝트입니다. 첫 샘플은 PostgreSQL에 저장된 최근 리뷰를 JSP 화면(`/reviews`)과 JSON API(`/api/v1/reviews`)로 제공합니다.

- Java 17, Maven, Spring Boot 4.1.3
- MyBatis 4.1.0, PostgreSQL JDBC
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
