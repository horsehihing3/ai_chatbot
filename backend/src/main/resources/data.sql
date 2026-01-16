-- 샘플 분양 단지 데이터
INSERT INTO complex (name, location, total_units, available_units, status) VALUES
('힐스테이트 도곡', '서울시 강남구 도곡동', 500, 120, 'ACTIVE'),
('힐스테이트 판교', '경기도 성남시 분당구 판교동', 800, 250, 'ACTIVE'),
('힐스테이트 청라', '인천시 서구 청라동', 1200, 450, 'ACTIVE'),
('힐스테이트 동탄', '경기도 화성시 동탄신도시', 1500, 680, 'ACTIVE'),
('힐스테이트 부산센트럴', '부산시 해운대구 우동', 600, 180, 'ACTIVE');

-- 추천 질문 템플릿 데이터
INSERT INTO question_template (category, title, content, sort_order, is_active) VALUES
('청약', '청약 자격 확인', '청약 자격 조건과 필요 서류를 알려주세요.', 1, TRUE),
('계약', '계약 절차 안내', '분양 계약 절차와 일정을 안내해 주세요.', 2, TRUE),
('금융', '중도금/대출 문의', '중도금 납부 일정과 대출 조건을 알려주세요.', 3, TRUE),
('시설', '단지 시설 안내', '커뮤니티 시설과 편의시설을 안내해 주세요.', 4, TRUE),
('입주', '입주 일정 확인', '입주 예정일과 입주 절차를 알려주세요.', 5, TRUE),
('혜택', '분양 혜택 문의', '현재 진행 중인 분양 혜택과 프로모션을 알려주세요.', 6, TRUE);

-- 샘플 대시보드 통계 데이터
INSERT INTO dashboard_stats (complex_id, stat_date, consultation_count, subscription_count, contract_count) VALUES
(1, CURRENT_DATE, 45, 120, 35),
(2, CURRENT_DATE, 62, 180, 48),
(3, CURRENT_DATE, 38, 95, 22),
(4, CURRENT_DATE, 85, 220, 65),
(5, CURRENT_DATE, 28, 75, 18);

-- 권한 데이터
INSERT INTO roles (role_code, role_name, description) VALUES
('SUPER_ADMIN', '슈퍼관리자', '모든 권한을 가진 최고 관리자'),
('SITE_ADMIN', '현장관리자', '담당 현장에 대한 모든 권한'),
('USER', '일반회원', '기본 사용자 권한 (관리자 메뉴 접근 불가)');

-- 관리자 계정 (슈퍼관리자)
INSERT INTO users (user_id, password, name, role_code, complex_id) VALUES
('admin', 'admin123', '슈퍼관리자', 'SUPER_ADMIN', NULL);

-- 현장관리자 샘플 계정
INSERT INTO users (user_id, password, name, role_code, complex_id) VALUES
('site_admin1', 'site123', '도곡현장 관리자', 'SITE_ADMIN', 1),
('site_admin2', 'site123', '판교현장 관리자', 'SITE_ADMIN', 2);
