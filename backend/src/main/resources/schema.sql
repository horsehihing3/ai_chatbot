-- 분양 단지 테이블
CREATE TABLE IF NOT EXISTS complex (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    location VARCHAR(200),
    total_units INT DEFAULT 0,
    available_units INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 추천 질문 템플릿 테이블
CREATE TABLE IF NOT EXISTS question_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(50) NOT NULL,
    title VARCHAR(100) NOT NULL,
    content VARCHAR(500) NOT NULL,
    sort_order INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE
);

-- 상담 이력 테이블
CREATE TABLE IF NOT EXISTS chat_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL,
    complex_id BIGINT,
    user_message TEXT,
    ai_response TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complex_id) REFERENCES complex(id)
);

-- 대시보드 통계 테이블
CREATE TABLE IF NOT EXISTS dashboard_stats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    complex_id BIGINT NOT NULL,
    stat_date DATE NOT NULL,
    consultation_count INT DEFAULT 0,
    subscription_count INT DEFAULT 0,
    contract_count INT DEFAULT 0,
    FOREIGN KEY (complex_id) REFERENCES complex(id)
);

-- 권한 테이블
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_code VARCHAR(30) NOT NULL UNIQUE,
    role_name VARCHAR(50) NOT NULL,
    description VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 회원 테이블
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    role_code VARCHAR(30) DEFAULT 'USER',
    complex_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complex_id) REFERENCES complex(id)
);
