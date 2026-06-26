CREATE TABLE IF NOT EXISTS url_mapping (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    original_url VARCHAR(2048) NOT NULL,
    tiny_code    VARCHAR(16)  NOT NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_url_mapping_original_url UNIQUE (original_url),
    CONSTRAINT uk_url_mapping_tiny_code    UNIQUE (tiny_code)
);
