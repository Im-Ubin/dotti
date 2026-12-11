# dotti

그룹 단위로 함께 보는 일정 관리 웹앱. 스케줄표 이미지/PDF를 AI로 분석해 일정을 한 번에 등록할 수 있다.

> 🚧 개발 중입니다. 현재는 프로젝트 골격과 CI만 갖춰진 상태입니다.

## 주요 기능 (예정)
- **그룹 일정 공유** — 그룹별로 일정을 관리하고, 하나의 통합 캘린더에서 보고 싶은 그룹만 골라 본다.
- **AI 일정 추출** — 스케줄표 이미지/PDF를 올리면 일정 초안을 추출한다. 확인·수정 후 저장(기본) 또는 자동 등록(선택).
- **알림** — 그룹 멤버가 일정을 바꾸면 앱 안 알림(🔔)으로 알려준다.
- **간편 로그인** — 카카오 로그인, 한 번 로그인하면 90일 유지.
- **PWA** — 휴대폰 홈 화면에 추가해 앱처럼 사용.

진행 상황은 [이슈](https://github.com/Im-Ubin/dotti/issues)에서 볼 수 있다.

## 기술 스택
| 영역 | 기술 |
|---|---|
| 백엔드 | Java 17, Spring Boot 3.5, Spring Data JPA, Flyway |
| DB | PostgreSQL 17 |
| 프론트엔드 | React 19, TypeScript, Vite |
| AI | Claude API |
| 테스트 / 린트 | JUnit 5, Testcontainers, Spotless / Vitest, ESLint |
| CI / 리뷰 | GitHub Actions, CodeRabbit, Dependabot |

## 프로젝트 구조
```
dotti/
├── src/                  # Spring Boot 백엔드
│   ├── main/java/com/dotti
│   └── main/resources/   # application.yml, db/migration (Flyway)
├── frontend/             # React 프론트엔드
├── docker-compose.yml    # 로컬 PostgreSQL
└── .github/              # CI, PR·이슈 템플릿, Dependabot
```

## 로컬 실행
### 준비물
- JDK 17
- Node.js 26 (`frontend/.nvmrc`), 최소 22.13 이상
- Docker (로컬 DB와 백엔드 테스트에 필요)

### 1. 환경변수
`.env.example`을 복사해 `.env`를 만들고 값을 채운다. `.env`는 커밋하지 않는다.

| 변수 | 설명 |
|---|---|
| `DB_URL` | JDBC URL (기본값 `jdbc:postgresql://localhost:5432/dotti`) |
| `DB_USERNAME` | DB 사용자 (기본값 `dotti`) |
| `DB_PASSWORD` | DB 비밀번호 (필수) |

### 2. DB 실행
```bash
docker compose up -d
```

### 3. 백엔드 (http://localhost:8080)
`DB_PASSWORD` 환경변수를 설정한 터미널에서 실행한다.
```bash
./gradlew bootRun
```
상태 확인: http://localhost:8080/actuator/health

### 4. 프론트엔드 (http://localhost:5173)
`/api` 요청은 백엔드(8080)로 프록시된다.
```bash
cd frontend
npm install
npm run dev
```

## 테스트
```bash
./gradlew spotlessCheck test
```
```bash
cd frontend && npm run lint && npm test && npm run build
```
- 백엔드 테스트는 Testcontainers로 PostgreSQL을 띄우므로 Docker가 실행 중이어야 한다.
- 포맷 오류는 `./gradlew spotlessApply`로 자동 수정한다.

## 기여
브랜치 전략, 커밋·PR·이슈 규칙, 라벨, 머지 방식은 [CONTRIBUTING.md](CONTRIBUTING.md)를 따른다.
