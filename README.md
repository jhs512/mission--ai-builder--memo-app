# KMP 노트

Kotlin Multiplatform + Compose Desktop으로 만든 로컬 마크다운 노트 앱입니다.

## 스크린샷

| 파일 트리 · 에디터 | 마크다운 미리보기 + 태그 |
|---|---|
| ![파일 트리](imgs/screenshot-01-filetree.png) | ![미리보기 태그](imgs/screenshot-02-preview-tags.png) |

| Split 뷰 · Wiki 링크 | Preview 모드 |
|---|---|
| ![Split 뷰](imgs/screenshot-03-split-wikilink.png) | ![Preview 모드](imgs/screenshot-04-preview-mode.png) |

**AI 채팅 패널**

![AI 채팅](imgs/screenshot-05-ai-chat.png)

---

## 주요 기능

### 편집기
- **멀티 탭** — 여러 파일 동시 편집
- **3가지 뷰 모드** — Edit / Preview / Split (`Ctrl+E`로 순환)
- **패널 분할** — 수평(`Ctrl+\`) / 수직(`Ctrl+Shift+\`)
- **Split 뷰 스크롤 동기화** — 편집 위치에 맞춰 미리보기가 따라옴
- **마크다운 렌더링** — GFM 지원 (표, 코드블록, 체크박스 등)

### 파일 관리
- **Vault** — 폴더 단위로 노트 저장소 선택
- **파일 트리** — 폴더/파일 계층 탐색
- **우클릭 컨텍스트 메뉴** — 열기 / 이름 바꾸기 / 복사 / 삭제
- **폴더 생성** — 사이드바 버튼 또는 폴더 우클릭

### 태그 시스템
- Frontmatter YAML에서 태그 자동 파싱
- Preview에서 태그를 chip 형태로 표시
- 태그 패널에서 태그별 파일 필터링

### Wiki 링크
- `[[노트이름]]` 형식으로 노트 간 연결
- Preview/Split 모드에서 클릭 시 해당 노트로 이동

### 검색
- 전체 텍스트 실시간 검색 (제목 · 내용 · 태그) — `Ctrl+Shift+F`

### AI 채팅
- `Ctrl+Shift+A`로 우측 채팅 패널 토글
- **Ollama** (로컬 모델) 또는 **API Key** 방식 선택
- 현재 편집 중인 노트를 컨텍스트로 주입 가능
- AI 응답의 코드블록을 노트에 직접 적용
- 대화 기록 영구 저장

### 터미널
- `Ctrl+\`` 으로 내장 터미널 토글
- Vault 경로가 초기 작업 디렉토리로 설정
- 명령 히스토리 + 탭 자동완성

### 테마
- 라이트 / 다크 / 시스템 테마 지원
- 사이드바 상단 아이콘으로 전환 (설정 자동 저장)

---

## 빠른 시작

### 요구사항

- JDK 17 이상
- Gradle (Wrapper 포함)

### 실행

```bash
git clone <repo-url>
cd mission--ai-builder--memo-app
./gradlew :composeApp:run
```

### 샘플 Vault 열기

앱 실행 후 사이드바의 📂 아이콘을 클릭해 저장소를 선택합니다.
바로 테스트하려면 repo 내 `sample-vault/` 폴더를 선택하세요.

```
sample-vault/
├── 개발/
│   ├── python-기초.md
│   ├── kotlin-coroutines.md
│   └── git-명령어.md
├── 일상/
│   ├── 독서-목록.md
│   └── 주간회고.md
├── 아이디어/
│   └── 앱-기능-아이디어.md
└── 위키링크-테스트.md   ← Wiki 링크 동작 확인용
```

---

## 단축키

| 단축키 | 기능 |
|--------|------|
| `Ctrl+S` | 저장 |
| `Ctrl+N` | 새 노트 |
| `Ctrl+W` | 탭 닫기 |
| `Ctrl+Tab` | 다음 탭 |
| `Ctrl+Shift+Tab` | 이전 탭 |
| `Ctrl+E` | 뷰 모드 순환 (Edit → Split → Preview) |
| `Ctrl+\` | 수평 패널 분할 |
| `Ctrl+Shift+\` | 수직 패널 분할 |
| `Ctrl+Shift+F` | 검색 |
| `Ctrl+Shift+A` | AI 채팅 토글 |
| `Ctrl+\`` | 터미널 토글 |

---

## AI 설정

`Ctrl+Shift+A` → ⚙️ 아이콘

### Ollama (로컬)
1. [Ollama](https://ollama.ai) 설치 후 모델 pull
   ```bash
   ollama pull llama3.2
   ```
2. Base URL: `http://localhost:11434` (기본값)
3. 모델명 입력 후 저장

### API Key
API Key와 모델명 입력 후 저장.

---

## 기술 스택

| | |
|---|---|
| UI | Compose Multiplatform (Desktop) |
| 언어 | Kotlin 2.1 |
| 비동기 | Kotlin Coroutines + Flow |
| 네트워크 | Ktor (OkHttp) |
| 파일 I/O | Okio |
| 마크다운 | multiplatform-markdown-renderer |
| 설정 저장 | `~/.config/mymemoapp/settings.json` |
| 채팅 기록 | `~/.config/mymemoapp/chat_history.json` |

---

## 과제 제출

리포지터리 FORK 후 PR을 보내주세요.
PR명 형식: `[BE12]홍길동`
