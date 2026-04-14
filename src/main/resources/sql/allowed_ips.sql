-- ============================================================
-- 허용 IP 관리 테이블 | MariaDB 10 호환
-- 서버 최초 실행 전에 이 SQL을 실행해 주세요
-- ============================================================

CREATE TABLE IF NOT EXISTS allowed_ips (
    id          INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ip_address  VARCHAR(50)  NOT NULL UNIQUE COMMENT 'IP 또는 prefix (예: 192.168.1.)',
    description VARCHAR(200) COMMENT '메모',
    enabled     TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '활성 여부',
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW() ON UPDATE NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='접근 허용 IP 목록';

-- 기본값: 로컬호스트 허용 (필요에 따라 수정)
INSERT IGNORE INTO allowed_ips (ip_address, description) VALUES
    ('127.0.0.1',         '로컬호스트 IPv4'),
    ('0:0:0:0:0:0:0:1',  '로컬호스트 IPv6');
