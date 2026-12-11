# ⚫ Dotti

그룹 단위로 함께 보는 일정 관리 웹앱. 스케줄표 이미지/PDF를 AI로 분석해 일정을 한 번에 등록할 수 있다.

</br>

## 주요 기능 (예정)
- **그룹 일정 공유** — 그룹별로 일정을 관리하고, 하나의 통합 캘린더에서 보고 싶은 그룹을 필터링해 확인할 수 있다
- **AI 일정 추출** — 스케줄표 이미지/PDF를 올리면 일정 초안을 추출한다. 확인·수정 후 저장(기본) 또는 자동 등록(선택)
- **알림** — 그룹 멤버가 일정을 등록/수정하면 앱 알림(🔔) 푸시
- **PWA** — 휴대폰 홈 화면에 추가해 앱처럼 사용
- **간편 로그인** — 카카오 로그인

진행 상황은 [이슈](https://github.com/Im-Ubin/dotti/issues)에서 볼 수 있다.

</br>

## 기술 스택
| 영역 | 기술 |
|---|---|
| 백엔드 | Java 17, Spring Boot 3.5, Spring Data JPA, Flyway |
| DB | PostgreSQL 17 |
| 프론트엔드 | React 19, TypeScript, Vite |
| AI | Claude API |
| 테스트 / 린트 | JUnit 5, Testcontainers, Spotless / Vitest, ESLint |
| CI / 리뷰 | GitHub Actions, CodeRabbit, Dependabot |

</br>

## 프로젝트 구조
```
dotti/
├── src/                  # Spring Boot 백엔드
│   ├── main/java/com/dotti
│   └── main/resources/   # application.yml, db/migration (Flyway)
├── frontend/             # React 프론트엔드
├── docker-compose.yml 
└── .github/
```
