#!/bin/bash
set -euo pipefail

: "${POSTGRES_USER:?POSTGRES_USER is required}"
: "${USER_DB_USERNAME:?USER_DB_USERNAME is required}"
: "${USER_DB_PASSWORD:?USER_DB_PASSWORD is required}"
: "${TRAVEL_DB_USERNAME:?TRAVEL_DB_USERNAME is required}"
: "${TRAVEL_DB_PASSWORD:?TRAVEL_DB_PASSWORD is required}"
: "${BOOKING_DB_USERNAME:?BOOKING_DB_USERNAME is required}"
: "${BOOKING_DB_PASSWORD:?BOOKING_DB_PASSWORD is required}"
: "${PAYMENT_DB_USERNAME:?PAYMENT_DB_USERNAME is required}"
: "${PAYMENT_DB_PASSWORD:?PAYMENT_DB_PASSWORD is required}"
: "${MEDIA_DB_USERNAME:?MEDIA_DB_USERNAME is required}"
: "${MEDIA_DB_PASSWORD:?MEDIA_DB_PASSWORD is required}"

psql --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" --set=ON_ERROR_STOP=1 \
  --set=user_db_user="$USER_DB_USERNAME" --set=user_db_password="$USER_DB_PASSWORD" \
  --set=travel_db_user="$TRAVEL_DB_USERNAME" --set=travel_db_password="$TRAVEL_DB_PASSWORD" \
  --set=booking_db_user="$BOOKING_DB_USERNAME" --set=booking_db_password="$BOOKING_DB_PASSWORD" \
  --set=payment_db_user="$PAYMENT_DB_USERNAME" --set=payment_db_password="$PAYMENT_DB_PASSWORD" \
  --set=media_db_user="$MEDIA_DB_USERNAME" --set=media_db_password="$MEDIA_DB_PASSWORD" <<'SQL'
CREATE ROLE :"user_db_user" LOGIN PASSWORD :'user_db_password';
CREATE DATABASE user_db OWNER :"user_db_user";

CREATE ROLE :"travel_db_user" LOGIN PASSWORD :'travel_db_password';
CREATE DATABASE travel_db OWNER :"travel_db_user";

CREATE ROLE :"booking_db_user" LOGIN PASSWORD :'booking_db_password';
CREATE DATABASE booking_db OWNER :"booking_db_user";

CREATE ROLE :"payment_db_user" LOGIN PASSWORD :'payment_db_password';
CREATE DATABASE payment_db OWNER :"payment_db_user";

CREATE ROLE :"media_db_user" LOGIN PASSWORD :'media_db_password';
CREATE DATABASE media_db OWNER :"media_db_user";
SQL
