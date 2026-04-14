SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS allowed_ips (
    id          INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ip_address  VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(200),
    enabled     TINYINT(1)   NOT NULL DEFAULT 1,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW() ON UPDATE NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO allowed_ips (ip_address, description) VALUES
    ('127.0.0.1',        '로컬호스트 IPv4'),
    ('0:0:0:0:0:0:0:1', '로컬호스트 IPv6');

CREATE TABLE IF NOT EXISTS boards (
    id    INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS authors (
    id            INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    display_name  VARCHAR(100),
    created_at    TIMESTAMP DEFAULT NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS categories (
    id    INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS posts (
    id            INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    post_no       INT          NOT NULL,
    board_id      INT          NOT NULL,
    title         VARCHAR(500) NOT NULL,
    author_id     INT,
    category_id   INT,
    related_data  VARCHAR(200),
    view_count    INT          DEFAULT 0,
    written_at    TIMESTAMP    NULL,
    body          TEXT,
    body_length   INT AS (char_length(body)) STORED,
    created_at    TIMESTAMP DEFAULT NOW(),
    UNIQUE KEY uq_board_post (board_id, post_no),
    FOREIGN KEY (board_id)    REFERENCES boards(id),
    FOREIGN KEY (author_id)   REFERENCES authors(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX IF NOT EXISTS idx_posts_author   ON posts(author_id);
CREATE INDEX IF NOT EXISTS idx_posts_category ON posts(category_id);
CREATE INDEX IF NOT EXISTS idx_posts_written  ON posts(written_at);
CREATE INDEX IF NOT EXISTS idx_posts_board    ON posts(board_id);
