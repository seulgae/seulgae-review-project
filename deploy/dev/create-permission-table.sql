-- Redis 권한 캐시 과제의 AS-IS 구조가 전체 권한 목록을 적재하는 테이블이다.
BEGIN;
SET LOCAL ROLE review_owner;

CREATE TABLE IF NOT EXISTS review.tb_permission (
    perm_code varchar(20) PRIMARY KEY,
    name varchar(100) NOT NULL,
    group_code varchar(20) NOT NULL
);

GRANT SELECT, INSERT, DELETE ON review.tb_permission TO review_admin;

COMMIT;
