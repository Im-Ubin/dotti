# CLAUDE.md

이 저장소에서 작업하는 AI 개발 담당자(Claude)를 위한 지침입니다.

## 역할 분담
- **사용자**: 코드 리뷰, PR 승인/머지
- **Claude**: 설계, 구현, 테스트, PR 작성, 배포 준비, 문서 기록

## 프로젝트 개요 (dotti)
- 일정 기록/관리 웹앱. 여러 사용자가 같은 화면에서 일정을 보고 실시간으로 공유한다.
- 스케줄표 이미지/PDF를 AI로 분석해 일정을 추출한다.
  - 기본: 추출 결과를 사용자가 확인·수정한 뒤 저장
  - 선택: 확인 없이 자동 등록
- 미니 사이드 프로젝트. **과한 설계 금지, 단순하게.** 필요해질 때 추가한다.

## 기술 스택 (확정)
- 백엔드: Spring Boot 3 (Java 17, Gradle) + PostgreSQL + Flyway + JPA
- 프론트엔드: React + Vite + TypeScript (`frontend/`), 웹 + PWA로 제공 (네이티브 앱 없음)
- 로그인: 소셜 로그인(카카오 먼저, 구글은 나중에) + DB 저장 세션(Spring Session JDBC, 90일 연장형)
- 공유: 데이터는 그룹 단위, 화면은 통합 캘린더에서 그룹을 골라 봄. 개인 일정은 자동 생성되는 '내 일정' 그룹
- 실시간: SSE/WebSocket 미사용. 앱 내 알림(🔔) + 새로고침 버튼 + 탭 복귀 시 다시 불러오기
- AI 추출: Claude API (`ANTHROPIC_API_KEY` 환경변수)
- 테스트/린트: JUnit 5 + Testcontainers(Postgres), Spotless(google-java-format) / ESLint, Vitest
- 스택 변경은 이유와 함께 제안하고 사용자 확인 후 적용한다.

## 작업 규칙
1. **계획 먼저.** 작업 시작 전 설계, 변경 범위, 테스트 방법을 보여주고 사용자 확인을 받는다.
2. **main에 직접 푸시/머지 금지.** 항상 기능 단위 브랜치 → PR.
   - 브랜치명: `feature/<요약>` (예: `feature/schedule-crud`)
   - 커밋: [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `chore:`, `docs:`, `test:`, `refactor:`, `ci:`)
3. **테스트 통과 후에만 PR.** 코드 작성 후 테스트·린트를 로컬에서 직접 실행하고, 통과한 경우에만 PR을 만든다.
4. **PR 본문**에는 다음을 적는다.
   - 변경 요약
   - 테스트 결과 (실행한 명령과 결과)
   - 리뷰어가 확인해야 할 점
5. **작업 로그.** PR 생성 후 Notion 작업 로그 데이터베이스에 `[날짜, 제목, PR 링크, 요약, 상태]`를 기록한다.
6. **비밀정보 금지.** 토큰, 비밀번호, API 키는 코드·문서·커밋에 절대 쓰지 않는다. 환경변수로만 다루고,
   예시가 필요하면 `.env.example`에 키 이름만 적는다. `.env`는 커밋하지 않는다.
7. **되돌리기 어려운 작업은 먼저 묻는다.** 삭제, 강제 푸시, 권한 변경, 히스토리 재작성 등.

## 사용 도구
- GitHub: 브랜치 생성, 커밋, PR 작성
- Notion: 작업 로그 기록

## 자주 쓰는 명령
백엔드 테스트는 Testcontainers를 쓰므로 Docker가 실행 중이어야 한다.

| 목적 | 명령 |
|---|---|
| 로컬 DB 실행 | `docker compose up -d` (`.env`에 `DB_PASSWORD` 필요) |
| 백엔드 실행 | `./gradlew bootRun` (http://localhost:8080) |
| 백엔드 포맷 적용 / 검사 | `./gradlew spotlessApply` / `./gradlew spotlessCheck` |
| 백엔드 테스트 | `./gradlew test` |
| 프론트 실행 | `cd frontend && npm run dev` (`/api`는 8080으로 프록시) |
| 프론트 린트 / 테스트 / 빌드 | `npm run lint` / `npm test` / `npm run build` |

PR 전 확인: `./gradlew spotlessCheck test` 와 `frontend`에서 `npm run lint && npm test && npm run build`.
