CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    google_id VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    name VARCHAR(150),
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_google_id UNIQUE (google_id)
);

CREATE TABLE vocabulary_cards (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    word VARCHAR(150) NOT NULL,
    word_type VARCHAR(30) NOT NULL,
    article VARCHAR(10),
    translation VARCHAR(255) NOT NULL,
    image_url VARCHAR(500),
    grammar_data JSON,
    examples JSON,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_cards_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_cards_user (user_id)
);

CREATE TABLE card_progress (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    card_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    review_count INT NOT NULL DEFAULT 0,
    last_reviewed_at DATETIME(6),
    next_review_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_card_progress_user_card UNIQUE (user_id, card_id),
    CONSTRAINT fk_progress_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_progress_card FOREIGN KEY (card_id) REFERENCES vocabulary_cards (id) ON DELETE CASCADE
);
