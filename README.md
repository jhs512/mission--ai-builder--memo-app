# Memo

macOS 전용 데스크톱 메모 앱. Kotlin Multiplatform + Compose Multiplatform으로 구축한 리치 텍스트 에디터.

---

## 주요 기능

| 기능 | 단축키 | 설명 |
|------|--------|------|
| 새 메모 | — | 상단 `+` 버튼 |
| 전체 선택 | ⌘A | 에디터 내 모든 텍스트 선택 |
| 굵게 | ⌘B | 선택 영역 또는 이후 입력에 적용 |
| 이탤릭 | ⌘I | 선택 영역 또는 이후 입력에 적용 |
| 밑줄 | ⌘U | 선택 영역 또는 이후 입력에 적용 |
| 취소선 | ⇧⌘S | 선택 영역 또는 이후 입력에 적용 |
| 텍스트 색상 | 툴바 색상 버튼 | 검정·빨강·파랑·초록·노랑 |
| 하이라이트 | 툴바 형광 버튼 | 노랑·연두·분홍 |
| 타임스탬프 삽입 | ⌘T | `2026-04-25 14:30` 형식으로 커서에 삽입 |
| 현재 위치 삽입 | ⌘P | IP 기반 위치 정보 삽입 (예: `📍 Seoul, South Korea`) |
| 파일 첨부 | 툴바 📎 또는 드래그앤드롭 | 이미지는 썸네일, 그 외는 파일 아이콘으로 표시 |
| 오디오 녹음 | ⌘R | 녹음 후 인라인 ▶ 재생 카드로 표시 |
| URL 미리보기 | 자동 감지 | 텍스트 내 URL 감지 후 OG 메타데이터 카드 표시 |
| 노트 잠금 | 툴바 🔒 | AES-256-GCM + PBKDF2 암호화, 비밀번호로 잠금/해제 |
| 프린트 | 툴바 🖨 | 시스템 프린트 다이얼로그 |
| 미니맵 | 툴바 🗺 | 에디터 우측 색상 미니맵 토글 |
| 카테고리 | 사이드바 | 메모를 폴더(카테고리)로 분류 |
| 휴지통 | 사이드바 하단 | 삭제된 메모 복원, 30일 후 자동 영구 삭제 |
| 메모 삭제 | Backspace / Delete | 메모 목록 포커스 상태에서 선택 메모를 휴지통으로 이동 |
| 마크다운 강조 | 자동 | 헤더, 굵게/이탤릭, 코드블록 구문 강조 |
| 다크 모드 | 툴바 ☀️/🌙 | 밝기 테마 전환 |
| 자동 저장 | 자동 | 실제 내용 변경 시에만 600ms 디바운스로 SQLite에 저장 |

---

## 사용법

### 메모 작성

1. `+` 버튼으로 새 메모 생성
2. 에디터에 바로 입력 (클릭 불필요 — 자동 포커스)
3. 에디터 상단 카테고리 선택 영역을 클릭해 분류 지정
4. 자동으로 저장됨 (별도 저장 불필요)

### 서식

- 텍스트를 드래그해 선택한 뒤 툴바 버튼 또는 단축키 사용
- 선택 없이 버튼을 누르면 이후 입력되는 텍스트에 적용 (pending 모드)
- 같은 버튼을 다시 누르면 서식 해제 (토글)
- ⌘A로 전체 선택 후 서식을 일괄 적용 가능

### 마크다운

입력과 동시에 구문 강조됨:

```
# H1 제목
## H2 제목
**굵게** *이탤릭* `인라인 코드`

```python
def hello():
    print("world")
```
```

### 파일 첨부

- 툴바 📎 버튼 → 네이티브 파일 선택 다이얼로그
- 파일을 앱 창으로 드래그앤드롭 (복수 파일 동시 지원)
- `~/Library/Application Support/Memo/attachments/` 에 복사됨
- 이미지: 140×80 썸네일, 클릭 시 시스템 뷰어로 열기
- WAV 오디오: 인라인 ▶/⏸ 재생 버튼
- 기타 파일: 파일 형식 아이콘, 클릭 시 기본 앱으로 열기
- `✕` 버튼으로 첨부 제거

### 오디오 녹음

1. ⌘R 또는 🎙 버튼으로 녹음 시작 (버튼이 빨간색으로 펄스)
2. 다시 ⌘R 또는 버튼 클릭으로 중지
3. 녹음 파일이 인라인 재생 카드로 자동 삽입됨
4. `rec_YYYY-MM-DD_HH-mm-ss.wav` 형식으로 저장

### URL 미리보기

- 에디터에 URL을 입력하면 1.5초 후 자동으로 OG 메타데이터를 가져옴
- 에디터 상단에 제목·설명·URL 카드 표시
- 카드 클릭 시 기본 브라우저에서 열기
- `✕`로 카드 닫기 (해당 세션에서 같은 URL은 다시 표시되지 않음)

### 노트 잠금

1. 툴바 🔒 버튼 클릭
2. 비밀번호(4자 이상) 입력 및 확인
3. 메모 목록에 자물쇠 아이콘 표시, 내용은 AES-256-GCM으로 암호화됨
4. 잠긴 메모 클릭 시 비밀번호 입력 다이얼로그 표시
5. 올바른 비밀번호 입력 시 복호화하여 편집 가능

### 프린트

- 툴바 🖨 버튼 클릭
- 시스템 프린트 다이얼로그에서 프린터/옵션 설정 후 인쇄

### 메모 삭제 및 휴지통

1. 메모 목록에서 메모를 클릭해 선택
2. **Backspace** 또는 **Delete** 키 → 휴지통으로 이동
3. 목록의 🗑 버튼 클릭도 동일하게 휴지통으로 이동 (즉시 영구 삭제 아님)
4. 사이드바 하단 **휴지통** 클릭 → 삭제된 메모 목록 표시
5. 메모 오른쪽 ↩ 버튼으로 개별 복원
6. 휴지통 탭 헤더 우측 **비우기** 버튼으로 전체 영구 삭제
7. 삭제 후 **30일이 지난 메모는 앱 시작 시 자동으로 완전 삭제**

---

## 데이터 저장 위치

모든 데이터는 macOS 사용자 홈 디렉토리 아래에 저장됩니다.

| 종류 | 저장 경로 |
|------|-----------|
| 메모 텍스트 | `~/Library/Application Support/Memo/memo.db` |
| 녹음 파일 | `~/Library/Application Support/Memo/attachments/rec_날짜_시간.wav` |
| 첨부 파일 | `~/Library/Application Support/Memo/attachments/파일명` |

- **메모(텍스트)**: SQLite 데이터베이스(`memo.db`)에 저장. 제목, 본문, 카테고리, 생성/수정 시각이 모두 포함되며, 잠금 메모는 AES-256-GCM으로 암호화된 상태로 동일 DB에 저장됨.
- **녹음**: 녹음 중지 시 `rec_2026-04-27_14-30-00.wav` 형식의 WAV 파일로 `attachments/` 폴더에 저장.
- **첨부 파일**: 파일 선택 다이얼로그 또는 드래그앤드롭으로 추가한 파일은 원본 파일명 그대로 `attachments/` 폴더에 복사.

터미널에서 직접 확인:

```bash
ls ~/Library/Application\ Support/Memo/
```

---

## 각 기능별 기술 스택

### 에디터 (Rich Text)

| 항목 | 내용 |
|------|------|
| 기본 에디터 | `BasicTextField` + `AnnotatedString` |
| 서식 상태 관리 | `RichTextState` — `SnapshotStateList<RichSpan>` / `FormatSpan` |
| 굵기·이탤릭·밑줄·취소선 | `SpanStyle(fontWeight / fontStyle / textDecoration)` |
| 텍스트 색상·하이라이트 | `SpanStyle(color / background)` |
| 마크다운 구문 강조 | `MarkdownParser` — 순수 텍스트 파싱, `SpanStyle` 레이어 오버레이 |
| IME 입력 (한글 등) | `TextFieldValue.composition: TextRange?` 보존으로 중복 입력 방지 |
| 직렬화 포맷 | `"c:start:end:#RRGGBB\|b:start:end\|a:filename"` 커스텀 문자열 |
| 단축키 | `onPreviewKeyEvent` — ⌘A/B/I/U/⇧S/R/T/P 처리 |
| 포커스 관리 | `LaunchedEffect(noteId)` — 노트 변경 시마다 에디터 자동 포커스 |

### 데이터 저장

| 항목 | 내용 |
|------|------|
| DB 엔진 | SQLite (JVM) |
| ORM | SQLDelight 2.0.2 — type-safe SQL 쿼리 생성 |
| 드라이버 | `JdbcSqliteDriver` |
| 마이그레이션 | `.sqm` 파일 버전 관리 (현재 schema v3) + `ensureColumns()` 안전망 |
| 저장 경로 | `~/Library/Application Support/Memo/memo.db` |
| 자동 저장 | `snapshotFlow.drop(1)` + `debounce(600ms)` + `collectLatest` |
| 더티 플래그 | 별도 `launch { snapshotFlow.drop(1).collect { dirty = true } }` — 즉시 감지, debounce와 분리 |

### 휴지통

| 항목 | 내용 |
|------|------|
| DB 컬럼 | `deleted_at INTEGER DEFAULT NULL` (migration `3.sqm`) |
| 소프트 삭제 | `moveToTrash` — `deleted_at = now()`로 표시, 행은 유지 |
| 복원 | `restoreNote` — `deleted_at = NULL` |
| 자동 만료 | 앱 시작 시 `purgeExpiredTrash(cutoff = now − 30일)` 실행 |
| 목록 필터 | `getAllNotes` / `getNotesByCategory` 모두 `WHERE deleted_at IS NULL` |
| 키보드 삭제 | `LazyColumn.focusable() + onPreviewKeyEvent` — Backspace/Delete 캡처 |
| 비우기 버튼 | `NoteList` 헤더 우측에 TextButton으로 표시 |

### 노트 잠금 (암호화)

| 항목 | 내용 |
|------|------|
| 알고리즘 | AES-256-GCM |
| 키 파생 | PBKDF2WithHmacSHA256, 120,000 iterations |
| IV | 96-bit (12 bytes), `SecureRandom` |
| 인증 태그 | 128-bit GCM tag |
| 구현 | `javax.crypto` (JVM 내장), 추가 라이브러리 없음 |
| 저장 방식 | `Base64(IV + ciphertext)` → DB `content` 컬럼, salt → `lock_salt` 컬럼 |
| 잠금 대상 | content + rich_data 를 구분자로 결합 후 암호화, 복호화 시 분리 복원 |

### 파일 첨부

| 항목 | 내용 |
|------|------|
| 파일 선택 | `java.awt.FileDialog` (네이티브 macOS 다이얼로그) |
| 드래그앤드롭 | `Modifier.dragAndDropTarget` + `DragData.FilesList` |
| 이미지 렌더링 | `loadImageBitmap(InputStream)` |
| 오디오 재생 | `javax.sound.sampled.Clip` (WAV 인라인 ▶/⏸) |
| 파일 열기 | `java.awt.Desktop.open(File)` |
| 상태 관리 | `RichTextState.attachments: SnapshotStateList<String>` |

### 오디오 녹음

| 항목 | 내용 |
|------|------|
| 캡처 | `javax.sound.sampled.TargetDataLine` |
| 포맷 | PCM, 44100Hz, 16-bit, 모노 |
| 저장 | `AudioSystem.write()` → WAV (`attachments/`) |
| 비동기 | `Dispatchers.IO`에서 캡처, scope 기본 디스패처에서 상태 업데이트 |

### URL 미리보기 (OG 태그)

| 항목 | 내용 |
|------|------|
| HTTP | `java.net.HttpURLConnection`, 타임아웃 5초, 리다이렉트 추적 |
| 파싱 | Kotlin `Regex` — `og:title`, `og:description`, `<title>` 폴백 |
| 타이밍 | `snapshotFlow(text).debounce(1500ms).collectLatest` |
| 상태 | `mutableStateMapOf<String, OGData>()` |
| 중복 방지 | `dismissedUrls: MutableSet<String>` — 닫은 URL은 재표시 안 함 |

### 위치 정보

| 항목 | 내용 |
|------|------|
| API | ip-api.com (무료, 키 불필요) |
| 응답 형식 | JSON (city, regionName, country 필드) |
| 파싱 | Kotlin `Regex` |
| 비동기 | `withContext(Dispatchers.IO)` |

### 프레임워크 / 빌드

| 항목 | 내용 |
|------|------|
| 언어 | Kotlin 2.2.20 |
| UI 프레임워크 | Compose Multiplatform 1.8.2 (Desktop) |
| 멀티플랫폼 구성 | Kotlin Multiplatform, `jvm("desktop")` 단일 타겟 |
| 빌드 도구 | Gradle 9.4.0 (Kotlin DSL) |
| 코루틴 | kotlinx-coroutines-core 1.10.1 + coroutines-swing (Main dispatcher) |
| 날짜/시간 | kotlinx-datetime 0.6.1 |

---

## 개발 중 발생한 문제 및 해결법

### 1. 한글 IME 입력 시 글자 중복

**현상**: `세상에` 를 입력하면 `ㅅ세셋세사상상ㅇ에` 처럼 조합 중인 글자가 중복으로 나타남.

**원인**: `BasicTextField`에서 `TextFieldValue`를 직접 재조립할 때 `composition: TextRange?` 필드를 `null`로 초기화하면, IME가 조합이 완료됐다고 착각하고 같은 글자를 다시 전송함.

**해결**: `RichTextState.buildValue()`에 `composition: TextRange?` 파라미터를 추가하고, `onValueChange`에서 받은 `newValue.composition`을 그대로 전달해 IME 상태를 보존.

```kotlin
fieldValue = buildValue(newText, newValue.selection, newValue.composition)
```

---

### 2. 녹음 시 `Main dispatcher is missing` 크래시

**현상**: 녹음 시작/중지 시 `IllegalStateException: Module with the Main dispatcher is missing`.

**원인**: `kotlinx-coroutines-swing` 의존성 누락. Compose Desktop에서 `Dispatchers.Main`은 Swing 이벤트 루프에 연결돼야 하며, 해당 모듈 없이는 Main 디스패처가 등록되지 않음.

**해결**:
- `build.gradle.kts`에 `kotlinx-coroutines-swing:1.10.1` 추가
- 코루틴 패턴을 `scope.launch { val result = withContext(Dispatchers.IO) { … }; updateState() }` 로 통일 — IO 작업과 상태 업데이트를 명확히 분리

---

### 3. 파일 첨부 텍스트 마커 렌더링 문제

**현상**: 파일 첨부 시 에디터에 `[📎 Screenshot.png]` 같은 raw 텍스트가 삽입되어 미리보기 없이 표시됨.

**원인**: 첨부 파일명을 텍스트로 삽입하는 구조여서 Compose 컴포저블(썸네일, 아이콘)과 텍스트 버퍼를 분리할 수 없었음.

**해결**: `RichTextState.attachments: SnapshotStateList<String>` 별도 관리. 파일명은 `attachmentFlow: SharedFlow<String>`을 통해 수집 → `richState.addAttachment()`. `EditorPane` 상단에 `AttachmentCard` 컴포저블 스트립을 추가해 이미지 썸네일 또는 파일 아이콘을 렌더링. 직렬화에 `a:filename` 접두사 추가.

---

### 4. 서식 직렬화 파싱 오류 (파일명에 콜론 포함)

**현상**: `Screenshot at 5:56.png` 처럼 `:` 가 포함된 파일명을 저장하면 로드 시 파싱 오류 발생.

**원인**: `part.split(":")` 로 전체를 분리해 토큰 수로 타입을 판별 → 파일명의 `:` 가 구분자로 오인됨.

**해결**: 첫 번째 `:` 만 분리해 타입과 나머지를 구분.

```kotlin
val sep = part.indexOf(':')
val type = part.substring(0, sep)
val rest = part.substring(sep + 1)  // 추가 콜론 포함 가능
```

---

### 5. `dragAndDropTarget` Unresolved Reference

**현상**: `import androidx.compose.ui.draganddrop.dragAndDropTarget` 가 컴파일 오류.

**원인**: Compose Multiplatform 1.8.x에서 `dragAndDropTarget` 확장 함수는 `androidx.compose.foundation.draganddrop` 패키지에 있음. `DragAndDropTarget`은 `@ExperimentalComposeUiApi` opt-in 필요.

**해결**:
```kotlin
@file:OptIn(ExperimentalComposeUiApi::class)
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.ui.draganddrop.DragData
import androidx.compose.ui.draganddrop.dragData
```

---

### 6. 밑줄 + 취소선 동시 적용 시 하나가 사라짐

**현상**: 같은 텍스트에 밑줄과 취소선을 함께 적용하면 나중에 적용한 것만 남음.

**원인**: `SpanStyle(textDecoration = X)` 가 나중에 적용되면 이전 decoration 을 덮어씀.

**해결**: 각 문자 위치에 적용된 모든 decoration 을 수집한 뒤 `TextDecoration.combine(list)` 로 병합해 단일 `SpanStyle` 로 적용.

---

### 7. DB 마이그레이션 폴백의 버전 과잉 갱신 문제

**현상**: 앱 재시작 시 `[SQLITE_ERROR] no such column: deleted_at` 오류 발생.

**원인**: 마이그레이션 실패 시 폴백으로 `PRAGMA user_version = targetVersion` 을 실행했는데, 이 때 `targetVersion` 이 최종 버전(3)으로 설정됨. 이후 재시작 시 `currentVersion(3) >= targetVersion(3)` 이라 `3.sqm` 이 아예 실행되지 않아 `deleted_at` 컬럼이 추가되지 않은 채로 남음.

**해결**: `ensureColumns()` 함수 추가. DB를 열 때마다 `PRAGMA table_info(Note)` 로 실제 컬럼 목록을 조회해 누락된 컬럼이 있으면 `ALTER TABLE` 로 직접 추가. 버전 관리가 꼬여도 스키마를 항상 올바르게 유지하는 멱등(idempotent) 안전망.

```kotlin
private fun ensureColumns(drv: SqlDriver) {
    val columns = drv.executeQuery(null, "PRAGMA table_info(Note)", mapper = { … }, 0).value
    if ("deleted_at" !in columns)
        drv.execute(null, "ALTER TABLE Note ADD COLUMN deleted_at INTEGER DEFAULT NULL", 0, null)
    // is_locked, lock_salt 도 동일하게 처리
    drv.execute(null, "PRAGMA user_version = ${MemoDatabase.Schema.version}", 0, null)
}
```

---

### 8. 메모 클릭만으로 목록 순서가 바뀌는 문제

**현상**: 메모를 클릭해 선택만 했는데 목록 맨 위로 이동함.

**원인**: `saveCurrentNote()` 가 항상 `repository.updateNote()` 를 실행해 `updated_at` 을 갱신. 목록이 `updated_at DESC` 정렬이므로 클릭만으로 순서가 바뀜.

**해결**: `noteIsDirty: Boolean` 더티 플래그 도입. `snapshotFlow.drop(1)` 으로 노트 로드 시의 최초 emission을 건너뛰고, 실제 키 입력이 있을 때만 `noteIsDirty = true` 로 세팅. `saveCurrentNote()` 는 `noteIsDirty` 가 `true` 일 때만 실행.

```kotlin
// drop(1) — 노트 최초 로드 emission 무시, 이후 편집부터만 dirty 감지
snapshotFlow { richState.text }.drop(1).collect { noteIsDirty = true }
```

---

### 9. 빠른 노트 전환 시 저장 누락

**현상**: 메모를 입력하고 600ms 이내에 다른 메모로 전환하면 내용이 저장되지 않음.

**원인**: `noteIsDirty = true` 가 debounce(600ms) 이후 자동저장 완료 시점에야 세팅됨. 600ms 안에 전환하면 `noteIsDirty` 가 여전히 `false` 라 `saveCurrentNote()` 가 조기 리턴.

**해결**: dirty 감지와 자동저장을 두 개의 병렬 코루틴으로 분리.

```kotlin
LaunchedEffect(selectedNoteId) {
    noteIsDirty = false
    // dirty 감지 — 즉시, debounce 없음
    launch {
        snapshotFlow { richState.text }.drop(1).collect { noteIsDirty = true }
    }
    // 자동저장 — 600ms 디바운스
    snapshotFlow { Triple(richState.text, …) }
        .drop(1).debounce(600L).collectLatest { (text, …) ->
            repository.updateNote(id, text, richState.serializeSpans())
        }
}
```

---

### 10. 카테고리 전환 시 최신 메모가 "제목 없는 메모"로 대체

**현상**: "모든 메모"에서 작성 중 카테고리로 이동하면, 해당 카테고리의 최신 메모 내용이 사라지고 "제목 없는 메모"로 대체됨.

**원인**: `saveCurrentNote()` 내부에서 `scope.launch { repository.updateNote(id, richState.text, …) }` 로 저장을 비동기 예약함. `onSelectCategory` 는 이 launch 를 예약한 직후 즉시 `richState.load(newNote.content, …)` 를 실행해 `richState` 를 새 노트 내용으로 덮어씀. 이후 예약된 save 코루틴이 실행되면 `richState.text` 가 이미 새 노트 내용(또는 빈 값)이므로, 이전 노트 ID 에 잘못된 내용을 씀.

추가로 `LaunchedEffect(selectedCategoryId)` 가 `onSelectCategory` 와 동시에 `refreshNotes()` 를 호출해 `notes` 상태가 두 개의 병렬 DB 쿼리로 경쟁적으로 갱신되는 부작용도 있었음.

**해결**:
1. `saveCurrentNote()` 에서 `scope.launch` 호출 **전에** `richState.text` 와 `richState.serializeSpans()` 를 지역변수에 캡처. launch 가 언제 실행되든 올바른 스냅샷을 사용.

```kotlin
fun saveCurrentNote() {
    if (!noteIsDirty) return
    val id = selectedNoteId ?: return
    if (currentNote()?.isLocked == true) return
    val text = richState.text           // launch 전에 캡처
    val spans = richState.serializeSpans()
    scope.launch {
        repository.updateNote(id, text, spans)
        noteIsDirty = false
    }
}
```

2. 중복 refresh 를 유발하는 `LaunchedEffect(selectedCategoryId)` 제거. `onSelectCategory` 가 이미 내부에서 `refreshNotes()` 를 처리하므로 불필요.

---

### 11. SQLDelight 쿼리 반환 타입 불일치 (`GetTrashedNotes`)

**현상**: `getTrashedNotes()` 결과에 `.toDomain()` 호출 시 컴파일 오류.

```
None of the following candidates is applicable:
fun Note.toDomain(): Note
```

**원인**: SQLDelight 는 `SELECT *` 쿼리라도 named query 에 대해 별도 데이터 클래스(`GetTrashedNotes`)를 생성함. 기존 `toDomain()` 은 `com.back.database.Note` 에 정의돼 있어 `GetTrashedNotes` 에 적용 불가.

**해결**: `NoteRepositoryImpl` 에 `GetTrashedNotes` 용 `toDomain()` 오버로드 추가.

```kotlin
private fun com.back.database.GetTrashedNotes.toDomain() = Note(
    id = id, title = title, content = content, richData = rich_data,
    categoryId = category_id, createdAt = created_at, updatedAt = updated_at,
    isLocked = is_locked == 1L, lockSalt = lock_salt, deletedAt = deleted_at,
)
```

---

### 12. 메모 작성 중 커서가 사라지는 문제

**현상**: 메모를 작성하는 도중 커서가 사라지고 포커스가 메모 목록으로 이동함. 타이핑하려면 에디터를 수동으로 다시 클릭해야 함.

**원인**: `NoteList` 에 추가한 `LaunchedEffect(notes) { focusRequester.requestFocus() }` 가 범인. 자동저장이 600ms 마다 `refreshNotes()` 를 호출 → `notes` 상태 갱신 → `LaunchedEffect(notes)` 발동 → LazyColumn 이 포커스를 가져감. 에디터가 포커스를 잃으므로 입력이 중단됨.

**해결**: `LaunchedEffect(notes)` 제거. 메모를 클릭할 때 LazyColumn 에 포커스를 주는 것은 click handler 의 `focusRequester.requestFocus()` 로 충분. 자동저장이 포커스에 영향을 주지 않게 됨.

---

### 13. 단축키 전체 불동작

**현상**: Backspace/Delete 키보드 삭제 지원 추가 후 ⌘B, ⌘I, ⌘A 등 에디터 단축키가 모두 작동하지 않음.

**원인**: 메모 목록에서 노트를 클릭하면 `NoteList` 의 click handler 가 `focusRequester.requestFocus()` 로 LazyColumn 에 포커스를 줌. 그 뒤로 에디터(`BasicTextField`)가 포커스를 되찾지 못함. `EditorPane` 의 `LaunchedEffect(Unit)` 은 최초 렌더링 시 딱 한 번만 실행되므로 이후 노트 전환에는 반응하지 않음.

**해결**: `EditorPane` 에 `noteId: Long?` 파라미터를 추가하고 `LaunchedEffect(noteId)` 로 변경. 선택된 노트가 바뀔 때마다 에디터가 포커스를 재요청하므로, 노트 클릭 직후 LazyColumn 이 포커스를 가져가더라도 에디터가 즉시 포커스를 회수함.

```kotlin
// EditorPane.kt
LaunchedEffect(noteId) { focusRequester.requestFocus() }

// MainScreen.kt
EditorPane(
    …
    noteId = selectedNoteId,
    …
)
```
