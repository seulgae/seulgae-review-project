BEGIN;
SET LOCAL ROLE review_owner;

CREATE TABLE IF NOT EXISTS review.tb_review (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title varchar(200) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP
);

GRANT SELECT ON review.tb_review TO review_admin;

INSERT INTO review.tb_review (title)
SELECT '첫 번째 샘플 리뷰'
WHERE NOT EXISTS (
    SELECT 1 FROM review.tb_review WHERE title = '첫 번째 샘플 리뷰'
);

COMMIT;
