# seulgae-review-project

면접 대비 기술 복습용 Spring 프로젝트입니다. 첫 샘플은 PostgreSQL에 저장된 최근 리뷰를 JSP 화면(`/reviews`)과 JSON API(`/api/v1/reviews`)로 제공합니다.

- Java 17, Maven, Spring Boot 4.1.3
- MyBatis 4.1.0, PostgreSQL JDBC, Flyway
- 오디세이와 같은 기능별 패키지 구조에 MyBatis XML 매퍼를 연결했습니다.

| 경로 | 역할 |
| --- | --- |
| `src/main/java/com/seulgae/review` | Spring Boot 진입점 |
| `review/controller` | HTTP 요청과 응답 처리 |
| `review/service`, `review/service/impl` | 조회 기능 계약과 구현 |
| `review/mapper` | MyBatis 매퍼 인터페이스 |
| `review/dto` | 조회 결과와 JSON 응답 |
| `src/main/webapp/WEB-INF/views/review/list.jsp` | 리뷰 목록 JSP |
| `src/main/resources/mapper` | MyBatis SQL |
| `src/main/resources/db/migration` | Flyway 테이블 및 샘플 데이터 |

DB 생성 및 접속은 [개발 서버 연결 가이드](docs/dev-server-setup.md)를 따르세요. DB 없이 빌드할 수 있습니다.

```powershell
mvn clean verify
```

JSP가 포함된 WAR는 `java -jar target/seulgae-review-project-0.0.1-SNAPSHOT.war`로 실행할 수 있습니다. 실행 전 개발 DB 환경변수를 설정하세요.
