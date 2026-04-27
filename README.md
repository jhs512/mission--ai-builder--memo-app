# MemoAppAi

Windows용 경량 메모장 — Kotlin Multiplatform + Compose Multiplatform으로 제작.

## 기능

- 새 파일 / 열기 / 저장 / 다른 이름으로 저장 (네이티브 Windows 파일 대화상자)
- 멀티라인 텍스트 편집
- 실행 취소 / 다시 실행
- 찾기 / 바꾸기 (대소문자 구분 옵션 포함)
- 미저장 변경 시 종료 전 저장 확인

## 단축키

| 기능 | 단축키 |
|------|--------|
| 새 파일 | Ctrl+N |
| 열기 | Ctrl+O |
| 저장 | Ctrl+S |
| 다른 이름으로 저장 | Ctrl+Shift+S |
| 실행 취소 | Ctrl+Z |
| 다시 실행 | Ctrl+Y |
| 찾기 | Ctrl+F |
| 바꾸기 | Ctrl+H |
| 찾기/바꾸기 닫기 | Escape |

## 빌드 및 실행

**개발 모드 실행:**
```
.\gradlew.bat :composeApp:run
```

**테스트 실행:**
```
.\gradlew.bat :composeApp:desktopTest
```

**Windows MSI 패키지 생성:**
```
.\gradlew.bat :composeApp:packageMsi
```
출력 경로: `composeApp/build/compose/binaries/main/msi/`

> MSI 패키징에는 **WiX Toolset 3.x** 가 PATH에 등록되어 있어야 합니다.
> 다운로드: https://wixtoolset.org

## 아키텍처

| 소스셋 | 역할 |
|--------|------|
| `commonMain` | UI 컴포저블, 상태(`AppState`), 파일 액션 함수 |
| `desktopMain` | `DesktopFileOperations` (AWT), `main.kt` 진입점 |

- **상태 관리**: `AppState` — `TextFieldState` (내장 Undo/Redo), mutableState 필드
- **파일 대화상자**: `java.awt.FileDialog` (Windows 네이티브)
- **메뉴/단축키**: Compose Desktop `MenuBar` composable
