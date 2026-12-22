CREATE TABLE short_urls (
                            id BIGSERIAL PRIMARY KEY,
                            short_code VARCHAR(8) NOT NULL UNIQUE,
                            original_url VARCHAR(2048) NOT NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            expires_at TIMESTAMP NOT NULL,
                            click_count BIGINT NOT NULL DEFAULT 0,
                            user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_short_urls_short_code ON short_urls(short_code);
CREATE INDEX idx_short_urls_user_id ON short_urls(user_id);