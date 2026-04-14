-- ============================================================
-- 컨테이너 최초 실행 시 자동 실행되는 초기화 SQL
-- allowed_ips 테이블 생성 (게시판 테이블은 별도 SQL로 임포트)
-- ============================================================

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS allowed_ips (
    id          INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ip_address  VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(200),
    enabled     TINYINT(1)   NOT NULL DEFAULT 1,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW() ON UPDATE NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 로컬호스트 기본 허용
INSERT IGNORE INTO allowed_ips (ip_address, description) VALUES
    ('127.0.0.1',        '로컬호스트 IPv4'),
    ('0:0:0:0:0:0:0:1', '로컬호스트 IPv6');
