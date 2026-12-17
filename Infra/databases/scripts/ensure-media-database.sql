-- Reconcile the Media Service database on every Ansible deployment.
-- Safe for an existing PostgreSQL volume: does not drop data or recreate the DB.

SELECT format(
    'CREATE ROLE %I LOGIN PASSWORD %L',
    :'media_db_user',
    :'media_db_password'
)
WHERE NOT EXISTS (
    SELECT FROM pg_roles WHERE rolname = :'media_db_user'
)
\gexec

ALTER ROLE :"media_db_user" WITH LOGIN PASSWORD :'media_db_password';

SELECT format(
    'CREATE DATABASE %I OWNER %I',
    'media_db',
    :'media_db_user'
)
WHERE NOT EXISTS (
    SELECT FROM pg_database WHERE datname = 'media_db'
)
\gexec

ALTER DATABASE media_db OWNER TO :"media_db_user";
