# dotti

여러 사람이 함께 보는 일정 관리 웹앱. 스케줄표 이미지/PDF를 AI로 분석해 일정을 등록할 수 있다.

## 구성
- `src/` — Spring Boot 백엔드 (Java 17, PostgreSQL, Flyway)
- `frontend/` — React + Vite + TypeScript

## 로컬 실행
1. `.env.example`을 `.env`로 복사하고 `DB_PASSWORD`를 채운다.
2. DB 실행: `docker compose up -d`
3. 백엔드: `./gradlew bootRun` (환경변수 `DB_PASSWORD` 필요)
4. 프론트엔드: `cd frontend && npm install && npm run dev`

## 테스트
- 백엔드: `./gradlew spotlessCheck test` (Docker 필요)
- 프론트엔드: `cd frontend && npm run lint && npm test && npm run build`
