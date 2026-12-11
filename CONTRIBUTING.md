# 협업 규칙

## 브랜치 전략
```
feature/* ──PR (Squash merge)──▶ dev ──릴리스 PR (Merge commit)──▶ main
```
- `dev`: 기본 브랜치. 기능 PR이 모이는 통합 브랜치.
- `main`: 배포 가능한 상태만. `dev`가 배포 가능해지면 릴리스 PR로 올린다.
- `main`, `dev`에는 직접 푸시하지 않는다. 항상 PR로만 반영한다.

| 브랜치 | 용도 | 예시 |
|---|---|---|
| `feature/<요약>` | 기능 개발 | `feature/kakao-login` |
| `chore/<요약>` | 빌드·설정·의존성·저장소 설정 변경 | `chore/remove-dependabot` |
| `fix/<요약>` | 버그 수정 | `fix/event-timezone` |
| `docs/<요약>` | 문서만 변경 | `docs/design-link` |

## 이슈
- 기능은 **기능 요청**, 버그는 **버그 리포트** 템플릿으로 이슈를 만든다.
- 작업은 이슈에서 시작하고, PR 본문에 `Closes #이슈번호`로 연결한다.
  (기본 브랜치 `dev`에 머지되면 이슈가 자동으로 닫힌다.)

## 커밋
[Conventional Commits](https://www.conventionalcommits.org/) 형식을 따른다.

```
<type>: <요약>
```
| type | 용도 |
|---|---|
| `feat` | 기능 추가 |
| `fix` | 버그 수정 |
| `refactor` | 동작 변화 없는 코드 개선 |
| `test` | 테스트 추가·수정 |
| `docs` | 문서 |
| `chore` | 빌드·설정·의존성 |
| `ci` | CI 설정 |

## PR
- 제목: 커밋과 같은 형식 (`feat: 카카오 로그인`). Squash merge 시 이 제목이 `dev`의 커밋 메시지가 된다.
- 본문: [PR 템플릿](.github/pull_request_template.md)을 채운다. 연결 이슈, 변경 요약, 리뷰 포인트, 설정 변경 설명, 테스트 결과, 확인이 필요한 점.
- 크기: 가능하면 리뷰할 코드 400줄 이하. 크면 나눈다.
- Assignee: PR·이슈 모두 담당자(`Im-Ubin`)를 지정한다.
- 머지 조건: CI 통과 + CodeRabbit 리뷰 확인 + 리뷰어 승인.

## 라벨
| 종류 | 라벨 | 붙이는 곳 |
|---|---|---|
| 유형 | `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `ci` | PR (커밋 type과 같게, 1개) |
| 이슈 유형 | `enhancement`(기능 요청), `bug`(버그 리포트) | 이슈 (템플릿이 자동으로 붙임) |
| 영역 | `backend`(`src/`), `frontend`(`frontend/`), `infra`(CI·Docker·배포·저장소 설정) | PR, 이슈 (해당하는 것 모두) |

## 로드맵
작업 진행 상황은 GitHub Project **Dotti 로드맵** 보드에서 관리한다 (Todo → In Progress → In Review → Done).
이슈를 만들면 보드에 추가하고, PR이 머지되어 이슈가 닫히면 자동으로 Done으로 이동한다.

## 머지 방식
| PR | 방식 | 이유 |
|---|---|---|
| `feature/*` → `dev` | **Squash merge** | PR 하나당 커밋 하나로 히스토리를 단순하게 유지 |
| `dev` → `main` (릴리스) | **Merge commit** | `dev`와 `main` 히스토리를 어긋나지 않게 유지 |

## 코드 리뷰
- CodeRabbit이 PR마다 자동으로 1차 리뷰를 남긴다 (설정: [.coderabbit.yaml](.coderabbit.yaml)).
- 리뷰어는 리뷰 포인트와 🔴 설정 항목을 중심으로 확인한다.

## 비밀정보
토큰, 비밀번호, API 키는 코드·문서·커밋에 쓰지 않는다. 환경변수로만 다루고, 필요한 키 이름은 `.env.example`에 적는다.
