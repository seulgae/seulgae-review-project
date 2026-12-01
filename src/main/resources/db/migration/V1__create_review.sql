CREATE TABLE review.tb_review (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title varchar(200) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO review.tb_review (title) VALUES ('첫 번째 샘플 리뷰');

GRANT SELECT ON review.tb_review TO review_admin;
