# AI Chatbot

AI 기반 챗봇 애플리케이션입니다. Spring Boot 백엔드와 JavaScript 프론트엔드로 구성되어 있습니다.

## 프로젝트 구조

```
ai_chatbot/
├── backend/          # Spring Boot 백엔드
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   └── resources/
│       └── test/
└── frontend/         # JavaScript 프론트엔드
    ├── index.html
    └── src/
```

## 기술 스택

### 백엔드
- Java
- Spring Boot
- Maven
- H2 Database / MySQL

### 프론트엔드
- HTML5
- JavaScript
- CSS3

## 시작하기

### 백엔드 실행

```bash
cd backend
./mvnw spring-boot:run
```

### 프론트엔드 실행

```bash
cd frontend
# 프론트엔드 서버 실행 (예: Live Server 사용)
```

## 주요 기능

- 사용자 인증 (로그인/회원가입)
- 역할 기반 권한 관리 (Super Admin, Site Admin, General User)
- AI 챗봇 대화 기능
- 관리자 메뉴

## 라이선스

MIT License
