\set ON_ERROR_STOP on

BEGIN;
CREATE ROLE review_owner NOLOGIN;
CREATE ROLE review_admin LOGIN NOINHERIT CONNECTION LIMIT 8;
GRANT review_owner TO review_admin
  WITH ADMIN FALSE, INHERIT FALSE, SET TRUE;
SET LOCAL password_encryption = 'scram-sha-256';
\password review_admin
COMMIT;

CREATE DATABASE review OWNER review_owner;

BEGIN;
REVOKE ALL ON DATABASE review FROM PUBLIC;
GRANT CONNECT ON DATABASE review TO review_admin;
COMMIT;

\connect review

BEGIN;
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
CREATE SCHEMA review AUTHORIZATION review_owner;
GRANT USAGE ON SCHEMA review TO review_admin;
COMMIT;
