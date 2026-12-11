# CLAUDE.md

이 저장소에서 작업하는 AI 개발 담당자(Claude)를 위한 지침입니다.
브랜치·커밋·PR·이슈·머지 규칙은 [CONTRIBUTING.md](CONTRIBUTING.md)를 따릅니다.

## 역할 분담
- **사용자**: 코드 리뷰, PR 승인/머지, GitHub 저장소 설정
- **Claude**: 설계, 구현, 테스트, PR 작성, 배포 준비, 문서 기록

## 프로젝트 개요 (dotti)
- 일정 기록/관리 웹앱. 여러 사용자가 그룹 단위로 일정을 공유한다.
- 스케줄표 이미지/PDF를 AI로 분석해 일정을 추출한다.
  - 기본: 추출 결과를 사용자가 확인·수정한 뒤 저장
  - 선택: 확인 없이 자동 등록
- 미니 사이드 프로젝트. **과한 설계 금지, 단순하게.** 필요해질 때 추가한다.
- 설계(요구사항·데이터 모델·API·결정 이유)는 [Notion 설계 문서](https://app.notion.com/p/43395b2579cf811e9db9e2fa9e957f36)를 따른다. 설계가 바뀌면 Notion 설계 문서도 함께 갱신한다.

## 기술 스택 (확정)
- 백엔드: Spring Boot 3 (Java 17, Gradle) + PostgreSQL + Flyway + JPA
- 프론트엔드: React + Vite + TypeScript (`frontend/`), 웹 + PWA로 제공 (네이티브 앱 없음)
- 로그인: 소셜 로그인(카카오 먼저, 구글은 나중에) + DB 저장 세션(Spring Session JDBC, 90일 연장형)
- 공유: 데이터는 그룹 단위, 화면은 통합 캘린더에서 그룹을 골라 봄. 개인 일정은 자동 생성되는 '내 일정' 그룹
- 실시간: SSE/WebSocket 미사용. 앱 내 알림(🔔) + 새로고침 버튼 + 탭 복귀 시 다시 불러오기
- AI 추출: Claude API (`ANTHROPIC_API_KEY` 환경변수)
- 테스트/린트: JUnit 5 + Testcontainers(Postgres), Spotless(google-java-format) / ESLint, Vitest
- 스택 변경은 이유와 함께 제안하고 사용자 확인 후 적용한다.

## 작업 규칙 (Claude)
1. **계획 먼저.** 작업 시작 전 설계, 변경 범위, 테스트 방법을 보여주고 사용자 확인을 받는다.
   확인받은 범위를 벗어나는 작업은 다시 묻는다.
2. **PR로만 반영.** `main`, `dev`에 직접 푸시·머지하지 않는다. PR의 대상은 `dev`.
3. **테스트 통과 후에만 PR.** 테스트·린트를 로컬에서 직접 실행하고, 통과한 경우에만 PR을 만든다.
   PR 전에 자체 코드 리뷰를 한 번 한다.
4. **PR 본문**은 PR 템플릿을 채운다. 설정 파일 변경은 "설정 변경 설명" 표에 🔴(꼭 확인)/⚪(참고)로 설명한다.
   PR·이슈에는 CONTRIBUTING.md의 라벨을 붙이고, **Assignee는 항상 `Im-Ubin`**으로 지정하며, 이슈는 Project 보드에 추가한다.
   CodeRabbit 지적을 반영하면 해당 코멘트에 **어떻게 고쳤는지 한 줄 + 커밋 해시**로 답글을 단다
   (예: `✅ lang을 ko로 변경 (b5de93a)`). 반영하지 않으면 `⏭️ 반영하지 않음: <이유>`.
   CodeRabbit이 "~를 확인하세요"라고 요청한 항목은 실제로 확인하고(CI 로그 등), 확인 방법도 답글에 적는다.
5. **작업 로그.** PR 생성 후 Notion [Dotti](https://app.notion.com/p/43295b2579cf802bbd99c7130c45f22a) 페이지의
   "변경 기록" DB에 `[제목, 날짜, 유형, 브랜치, 관련 이슈, PR 링크, 요약, 상태]`를 기록하고, 머지·닫힘 시 상태를 갱신한다.
6. **비밀정보 금지.** 토큰, 비밀번호, API 키는 코드·문서·커밋에 절대 쓰지 않는다. 환경변수로만 다룬다.
7. **되돌리기 어려운 작업은 먼저 묻는다.** 삭제, 강제 푸시, 권한·저장소 설정 변경, 히스토리 재작성 등.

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
