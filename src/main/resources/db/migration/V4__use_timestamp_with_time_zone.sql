ALTER TABLE users
ALTER COLUMN created_at TYPE TIMESTAMPTZ USING created_at AT TIME ZONE '${legacyTimeZone}';

ALTER TABLE short_urls
ALTER COLUMN created_at TYPE TIMESTAMPTZ USING created_at AT TIME ZONE '${legacyTimeZone}',
    ALTER COLUMN expires_at TYPE TIMESTAMPTZ USING expires_at AT TIME ZONE '${legacyTimeZone}';