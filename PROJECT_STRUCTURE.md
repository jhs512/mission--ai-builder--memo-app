# MemoApp — 요구사항 정의서 및 프로젝트 구조

> **최종 업데이트:** 2026-04-24

---

## 1. 개요

| 항목 | 내용 |
|------|------|
| 앱 이름 | MemoApp |
| 플랫폼 | macOS Desktop |
| 기술 스택 | Kotlin + Compose Multiplatform (JVM/Desktop) |
| 아키텍처 | MVVM |
| 저장 방식 | 로컬 JSON (`~/.memoapp/memos.json`) |
| JDK | Java 24 Temurin (Java 25 Kotlin DSL 파싱 버그 회피) |

---

## 2. 기능 요구사항

| ID | 기능 | 설명 | 상태 |
|----|------|------|------|
| F01 | 메모 CRUD | 작성·수정·삭제, 앱 재시작 후 데이터 유지 | ✅ |
| F02 | 사이드바 목록 | 메모 목록, 미리보기, 날짜, 색상 인디케이터 | ✅ |
| F03 | 제목 + 본문 | 구분된 입력 영역 | ✅ |
| F04 | 로컬 저장 | `kotlinx.serialization` → JSON 파일 자동 저장 | ✅ |
| F05 | 검색 | 제목·내용·태그 실시간 검색 | ✅ |
| F06 | 포매팅 툴바 | Bold / Italic / 취소선 / 코드 / H1~H3 / 목록 / 인용 / 수평선 | ✅ |
| F07 | 폰트 크기 | 툴바에서 10~32pt 조절, 메모별 저장 | ✅ |
| F08 | 이모지 피커 | 100개 이모지 그리드, 커서 위치에 삽입 | ✅ |
| F09 | 라이브 마크다운 | 타이핑 즉시 렌더링 (Preview 버튼 없음) | ✅ |
| F10 | 태그 / 색상 | 태그 버튼 → 모달에서 추가·삭제·색상 변경 | ✅ |
| F11 | 다크 모드 | 메뉴바 "보기"에서 전환 | ✅ |
| F12 | 배경색 | 메모별 10가지 색상 팔레트 | ✅ |
| F13 | PDF 내보내기 | 메뉴바 "파일 → PDF로 내보내기" (PDFBox) | ✅ |
| F14 | 사이드바 접기/펼치기 | `‹` 버튼으로 접기, 좌측 스트립 `›` 클릭으로 펼치기 | ✅ |
| F15 | 삭제 확인 다이얼로그 | 메모 삭제 전 AlertDialog로 2차 확인 | ✅ |
| F16 | 정렬 | 최신순 / 오래된순 / 이름순 | ✅ |
| F17 | 태그 필터 | `›` 버튼으로 펼치는 태그 필터 칩 | ✅ |

---

## 3. 기술 스택 및 의존성

```
Kotlin                 2.3.20
Compose Multiplatform  1.10.3   ← UI 프레임워크
kotlinx.serialization  1.8.1    ← JSON 직렬화
kotlinx.coroutines     1.10.2   ← 비동기 I/O
PDFBox                 3.0.3    ← PDF 생성
Java                   24 Temurin
Gradle                 8.14.3
```

### build.gradle.kts 의존성 구조
```
commonMain  ← compose UI, material3, serialization, lifecycle
jvmMain     ← compose.desktop, coroutines-swing, pdfbox
```

---

## 4. 프로젝트 디렉토리 구조

```
memoApp/
├── gradle/
│   ├── libs.versions.toml              # 버전 카탈로그 (중앙 버전 관리)
│   └── wrapper/gradle-wrapper.properties
├── composeApp/
│   ├── build.gradle.kts                # 플러그인 + 의존성 선언
│   └── src/
│       ├── commonMain/kotlin/com/back/
│       │   └── model/
│       │       └── Memo.kt             # ★ 데이터 모델 (@Serializable)
│       └── jvmMain/kotlin/com/back/
│           ├── main.kt                 # ★ 진입점 — Window + MenuBar
│           ├── App.kt                  # 루트 Composable
│           ├── data/
│           │   └── MemoRepository.kt   # ★ JSON 파일 I/O
│           ├── viewmodel/
│           │   └── MemoViewModel.kt    # ★ 상태 관리 (MVVM ViewModel)
│           ├── ui/
│           │   ├── theme/
│           │   │   └── AppTheme.kt     # Light/Dark 테마, 색상 팔레트
│           │   ├── screens/
│           │   │   └── MainScreen.kt   # ★ 전체 레이아웃 + 사이드바 토글
│           │   └── components/
│           │       ├── Sidebar.kt           # ★ 사이드바 (검색·정렬·필터·목록)
│           │       ├── MemoEditor.kt        # ★ 에디터 패널
│           │       ├── FormattingToolbar.kt # 마크다운 삽입 툴바
│           │       ├── MarkdownTransformation.kt  # ★ 라이브 마크다운 렌더링
│           │       ├── TagModal.kt          # ★ 태그 관리 모달 (색상 포함)
│           │       ├── EmojiPicker.kt       # 이모지 선택 팝업
│           │       └── MarkdownView.kt      # (Preview용 정적 렌더러)
│           └── util/
│               └── PdfExporter.kt      # PDF 내보내기 (PDFBox)
├── gradle.properties                   # java.home = Java 24, JVM 메모리 설정
├── PROJECT_STRUCTURE.md                # 이 문서
└── settings.gradle.kts
```

---

## 5. 아키텍처 다이어그램

```
┌─────────────────────────────────────────────────────────────┐
│  main.kt — application { Window + MenuBar }                  │
│  • 파일: 새 메모(⌘N), PDF 내보내기                            │
│  • 보기: 다크/라이트 모드 전환                                 │
│  • 메모: 삭제                                                 │
└────────────────────────┬────────────────────────────────────┘
                         │ remember { MemoViewModel() }
                         ▼
┌─────────────────────────────────────────────────────────────┐
│  MemoViewModel                                               │
│                                                              │
│  State:                                                      │
│    memos: List<Memo>          selectedMemoId: String?        │
│    searchQuery: String        isDarkMode: Boolean            │
│    selectedTag: String?       sortOrder: SortOrder           │
│                                                              │
│  Computed:                                                   │
│    filteredMemos  ← search + tag filter + sort 적용          │
│    allTags        ← 전체 메모에서 중복 제거 후 정렬            │
│    selectedMemo   ← selectedMemoId 로 단순 조회               │
│                                                              │
│  Actions:                                                    │
│    createMemo() selectMemo() updateMemo() deleteMemo()       │
└──────────┬────────────────────────────┬─────────────────────┘
           │ IO Thread                  │ State → UI
           ▼                            ▼
┌──────────────────┐        ┌──────────────────────────────────┐
│  MemoRepository  │        │  AppTheme (Light / Dark)          │
│                  │        │  └── MainScreen                   │
│  ~/.memoapp/     │        │       ├── [AnimatedVisibility]    │
│  memos.json      │        │       │    └── Sidebar            │
│                  │        │       │         ├── SearchField    │
│  loadMemos()     │        │       │         ├── SortButtons   │
│  saveMemos()     │        │       │         ├── [›] TagFilter │
│                  │        │       │         └── MemoListItem  │
└──────────────────┘        │       │              └── DeleteDialog
                            │       └── MemoEditor              │
                            │            ├── FormattingToolbar  │
                            │            │    └── EmojiPicker   │
                            │            ├── Title + [태그] + [🎨]
                            │            ├── TagChips (read-only)│
                            │            ├── BasicTextField      │
                            │            │    └── MarkdownTransformation
                            │            └── [TagModal]         │
                            └──────────────────────────────────┘
```

---

## 6. 데이터 모델

```kotlin
// commonMain/kotlin/com/back/model/Memo.kt
@Serializable
data class Memo(
    val id: String,                          // UUID — 고유 식별자
    val title: String = "",                  // 메모 제목
    val content: String = "",               // 본문 (마크다운 원문)
    val tags: List<String> = emptyList(),   // 태그 이름 목록
    val tagColors: Map<String, Long> = emptyMap(), // 태그별 ARGB 색상값
    val backgroundColor: Long = 0xFFFFFFFF, // 메모 배경색 (ARGB)
    val fontSize: Int = 15,                 // 기본 폰트 크기 (10~32pt)
    val createdAt: Long = 0L,              // 생성 시각 (Unix ms)
    val updatedAt: Long = 0L               // 수정 시각 (Unix ms)
)
```

> **직렬화 호환성:** `tagColors`가 없는 구 버전 JSON은 `MemoRepository`의
> `ignoreUnknownKeys = true` 설정으로 `emptyMap()` 기본값을 적용해 안전하게 로드됩니다.

---

## 7. UI 레이아웃

```
┌─────────────────────────────────────────────────────────────────────┐
│  메뉴바: 파일(새 메모 ⌘N / PDF 내보내기) | 보기(다크모드) | 메모(삭제) │
├────────────────────┬────────────────────────────────────────────────┤
│  SIDEBAR (240dp)   │  FORMATTING TOOLBAR                            │
│                    │  B I S ` │ H1 H2 H3 │ • ❝ — │ A− 15 A+ │ 😊 │
│  메모           + ‹│──────────────────────────────────────────────── │
│  ┌──────────────┐  │  제목 (Bold, fontSize+10)       [태그] [●색상] │
│  │ 🔍 검색...  │  │  ╭──────╮ ╭──────╮                            │
│  └──────────────┘  │  │#태그1│ │#태그2│  ← pill 형태, 태그별 색상  │
│  최신순 오래된순 이름순 ›│─────────────────────────────────────────── │
│  ── ── ── ── ── ──  │                                               │
│  3개의 메모         │  본문 (BasicTextField)                         │
│                    │  ↑ MarkdownTransformation 적용:                 │
│  ● 메모 제목        │    # 제목  →  크고 굵게 (마커는 희미)           │
│    미리보기 텍스트  │    **굵게** →  Bold (** 마커 희미)              │
│    ╭───╮╭───╮      │    *기울임* →  Italic                          │
│    │#태│││#업│ 방금│    `코드`   →  Monospace + 파란색               │
│    ╰───╯╰───╯      │                                               │
│  ● 두번째 메모      │                                               │
│    ...             │                                               │
└────────────────────┴────────────────────────────────────────────────┘

  사이드바 접힌 상태:
  ┌──┬────────────────────────────────────────────────────────────┐
  │ ›│  MemoEditor ...                                             │
  └──┴────────────────────────────────────────────────────────────┘
```

---

## 8. 주요 파일 코드 설명

### 8-1. `Memo.kt` — 데이터 모델
```kotlin
// 모든 메모의 단일 진실 소스(Single Source of Truth).
// @Serializable 로 kotlinx.serialization이 JSON ↔ Kotlin 객체 변환을 자동 처리.
// tagColors: Map<String, Long> 은 { "업무": 0xFFFF9500, "개인": 0xFF34C759 } 형태로 저장.

@Serializable
data class Memo(val id: String, val tagColors: Map<String, Long> = emptyMap(), ...)
```

---

### 8-2. `MemoRepository.kt` — 파일 I/O
```kotlin
// 앱 데이터를 ~/.memoapp/memos.json 에 저장·로드.
// Json { prettyPrint = true; ignoreUnknownKeys = true }
//   prettyPrint    → JSON을 사람이 읽기 좋게 포맷팅
//   ignoreUnknownKeys → 구버전 JSON 필드 누락 시 무시 (하위 호환)

class MemoRepository {
    private val dataFile = File(System.getProperty("user.home"), ".memoapp/memos.json")

    fun loadMemos(): List<Memo> = json.decodeFromString(dataFile.readText())
    fun saveMemos(memos: List<Memo>) = dataFile.writeText(json.encodeToString(memos))
}
```

---

### 8-3. `MemoViewModel.kt` — 상태 관리
```kotlin
// Compose의 mutableStateOf로 상태를 선언하면 해당 값이 바뀔 때 UI가 자동 재구성됨.
// filteredMemos는 computed property: searchQuery, selectedTag, sortOrder 셋 중 하나만
// 바뀌어도 Compose가 재계산을 트리거.

var sortOrder by mutableStateOf(SortOrder.NEWEST)   // enum: NEWEST / OLDEST / NAME

val filteredMemos: List<Memo>
    get() {
        var result = memos
        // 1단계: 검색어 필터
        if (searchQuery.isNotEmpty()) result = result.filter { ... }
        // 2단계: 태그 필터
        selectedTag?.let { tag -> result = result.filter { it.tags.contains(tag) } }
        // 3단계: 정렬
        result = when (sortOrder) {
            SortOrder.NEWEST -> result.sortedByDescending { it.updatedAt }
            SortOrder.OLDEST -> result.sortedBy { it.updatedAt }
            SortOrder.NAME   -> result.sortedBy { it.title.lowercase() }
        }
        return result
    }

// IO 스레드에서 저장, Main 스레드에서 상태 갱신
private fun persistMemos() {
    val snapshot = memos        // 캡처 후 코루틴 전달 (race condition 방지)
    scope.launch { repository.saveMemos(snapshot) }
}
```

---

### 8-4. `MainScreen.kt` — 사이드바 접기/펼치기
```kotlin
// AnimatedVisibility + expandHorizontally/shrinkHorizontally 로
// 사이드바를 부드럽게 열고 닫음.
// 접힌 상태에서는 22dp 짜리 클릭 가능한 스트립을 좌측에 표시.

var sidebarVisible by remember { mutableStateOf(true) }

AnimatedVisibility(
    visible = sidebarVisible,
    enter = expandHorizontally(expandFrom = Alignment.Start),
    exit  = shrinkHorizontally(shrinkTowards = Alignment.Start)
) {
    Sidebar(vm = vm, onCollapse = { sidebarVisible = false })
}

if (!sidebarVisible) {
    Box(Modifier.width(22.dp).fillMaxHeight().clickable { sidebarVisible = true }) {
        Text("›")   // 클릭하면 다시 펼쳐짐
    }
}
```

---

### 8-5. `MarkdownTransformation.kt` — 라이브 마크다운 (핵심)
```kotlin
// VisualTransformation: BasicTextField의 raw 텍스트는 그대로 두고
// 화면에 보이는 형태만 변환. OffsetMapping.Identity → 문자 수가 1:1 유지되므로
// 커서 위치 계산이 정확하게 작동.

class MarkdownTransformation(...) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(buildAnnotated(text.text), OffsetMapping.Identity)
}

// 렌더링 전략:
//   # 제목  → "# " 마커는 파란색 22% 투명도, 본문은 1.65× 크기 Bold
//   **텍스트** → "**" 마커는 20% 투명도, 텍스트는 FontWeight.Bold
//   *텍스트*   → "*"  마커 투명, 텍스트 FontStyle.Italic
//   `코드`     → "`"  마커 투명, 텍스트 Monospace + 액센트 색
//   ~~취소선~~ → "~~" 마커 투명, TextDecoration.LineThrough

// 왜 마커를 숨기지 않는가?
//   OffsetMapping.Identity는 원본 문자 ↔ 변환 문자가 1:1 매핑이어야 함.
//   마커를 제거하면 글자 수가 달라져 커서 위치가 틀어지므로
//   투명도를 낮추는 방식으로 "보이지 않는 것처럼" 처리.
```

---

### 8-6. `TagModal.kt` — 태그 관리 모달
```kotlin
// Dialog { Surface { ... } } 패턴: AlertDialog 대신 직접 Dialog를 사용해
// 레이아웃을 자유롭게 커스터마이징.
//
// 상태 관리 전략:
//   - localTags, localColors를 remember로 복사해서 로컬에서 편집
//   - "확인" 버튼을 눌러야만 onUpdate(memo.copy(...))로 ViewModel에 반영
//   - "취소" 시 로컬 변경 사항은 버려짐

var localTags   by remember { mutableStateOf(memo.tags) }
var localColors by remember { mutableStateOf(memo.tagColors) }

// 색상 선택 시 불변 Map을 새 Map으로 교체 (Compose 재구성 트리거)
onColorSelect = { newColor ->
    localColors = localColors.toMutableMap().also { it[tag] = newColor }
}

// 태그별 9가지 색상 옵션 (TAG_COLOR_OPTIONS):
// 파란색 0xFF007AFF, 초록색 0xFF34C759, 빨간색 0xFFFF3B30,
// 주황색 0xFFFF9500, 보라색 0xFFAF52DE, 분홍색 0xFFFF2D55,
// 하늘색 0xFF5AC8FA, 노란색 0xFFFFCC00, 회색 0xFF636366
```

---

### 8-7. `Sidebar.kt` — 삭제 확인 + 필터 토글
```kotlin
// 삭제 확인: 호버 시 표시되는 × 버튼이 showDeleteDialog = true 로 설정,
// AlertDialog가 렌더링되어 2차 확인을 받은 후에만 ViewModel.deleteMemo() 호출.

var showDeleteDialog by remember { mutableStateOf(false) }

if (showDeleteDialog) {
    AlertDialog(
        title = { Text("메모 삭제") },
        text  = { Text("\"${memo.title}\" 메모를 삭제하시겠습니까?") },
        confirmButton = { Button(colors = error) { "삭제" } },
        dismissButton = { TextButton { "취소" } }
    )
}

// 태그 필터 토글: filterExpanded 상태로 칩 행 표시 여부 제어.
// vm.allTags가 비어 있으면 버튼 자체를 숨김.

var filterExpanded by remember { mutableStateOf(false) }

// "›" 클릭 → filterExpanded = true → 태그 칩 Row 렌더링
// "▾" 클릭 → filterExpanded = false → 칩 Row 사라짐
```

---

### 8-8. `MemoEditor.kt` — 에디터 구성
```kotlin
// MarkdownTransformation을 BasicTextField에 연결.
// textColor, accentColor, fontSize가 바뀔 때만 새 인스턴스 생성.

val mdTransform = remember(textColor, colors.primary, memo.fontSize) {
    MarkdownTransformation(textColor, colors.primary, memo.fontSize.toFloat())
}

BasicTextField(
    value = contentValue,
    onValueChange = { contentValue = it; save(c = it.text) },
    visualTransformation = mdTransform,   // ← 여기에 적용
    ...
)

// 배경색에 따른 텍스트 색상 자동 조정 (가독성 보장):
// 배경의 밝기(luminance)가 0.4 미만이면 흰색 텍스트, 아니면 기본 텍스트 색.
private fun adaptTextColor(bg: Color, default: Color): Color {
    val lum = 0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue
    return if (lum < 0.4f) Color(0xFFF2F2F7) else default
}
```

---

### 8-9. `PdfExporter.kt` — PDF 생성
```kotlin
// PDFBox로 A4 PDF 생성. 마크다운 문법을 파싱해 폰트/크기를 다르게 적용.
// 한글은 PDType1Font(Helvetica)가 지원하지 않으므로 '?' 로 대체 처리.
// (한글 PDF 지원은 TTF 임베딩 필요 — 추후 개선 포인트)

PDDocument().use { doc ->
    val bold    = PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD)
    val regular = PDType1Font(Standard14Fonts.FontName.HELVETICA)

    // 페이지가 꽉 차면 자동으로 새 페이지 추가
    fun checkSpace(needed: Float) { if (y - needed < margin) newPage() }

    // 줄 자동 줄바꿈 (word wrap)
    fun writeWrapped(text: String, font: PDType1Font, size: Float) {
        // 단어 단위로 분리 → 현재 줄에 추가했을 때 폭 초과하면 새 줄
    }
}
```

---

## 9. 마크다운 지원 문법

| 문법 | 에디터 표시 | 비고 |
|------|------------|------|
| `# 제목` | 1.65× 크기, Bold, 마커 희미 | H1 |
| `## 제목` | 1.35× 크기, Bold | H2 |
| `### 제목` | 1.15× 크기, SemiBold | H3 |
| `**텍스트**` | **굵게**, `**` 마커 희미 | Bold |
| `*텍스트*` | *기울임*, `*` 마커 희미 | Italic |
| `~~텍스트~~` | ~~취소선~~, `~~` 마커 희미 | Strikethrough |
| `` `코드` `` | `Monospace + 파란색` | Inline Code |
| `- 항목` | 불릿 문자 파란색, 내용 일반 | Bullet List |
| `> 인용` | 기울임 + `> ` 마커 파란색 | Blockquote |
| `---` | 희미한 구분선 텍스트 | Horizontal Rule |

---

## 10. 태그 색상 팔레트

| 색상명 | Hex | 용도 예시 |
|--------|-----|----------|
| 파란색 | `#007AFF` | 기본값 |
| 초록색 | `#34C759` | 완료, 성공 |
| 빨간색 | `#FF3B30` | 중요, 긴급 |
| 주황색 | `#FF9500` | 업무, 주의 |
| 보라색 | `#AF52DE` | 개인, 창의 |
| 분홍색 | `#FF2D55` | 아이디어 |
| 하늘색 | `#5AC8FA` | 학습, 참고 |
| 노란색 | `#FFCC00` | 메모, 임시 |
| 회색   | `#636366` | 보관, 완료 |

---

## 11. 저장 경로

| 항목 | 경로 |
|------|------|
| 메모 데이터 | `~/.memoapp/memos.json` |
| PDF 내보내기 | 사용자가 저장 다이얼로그로 선택한 경로 |

---

## 12. 단축키 및 메뉴

| 단축키 / 메뉴 경로 | 기능 |
|-------------------|------|
| ⌘N | 새 메모 생성 |
| 사이드바 헤더 `+` | 새 메모 생성 |
| 사이드바 헤더 `‹` | 사이드바 접기 |
| 좌측 스트립 `›` | 사이드바 펼치기 |
| 메모 호버 → `×` | 삭제 확인 다이얼로그 표시 |
| 에디터 `[태그]` 버튼 | 태그 관리 모달 열기 |
| 에디터 `[●]` 버튼 | 배경색 팔레트 팝업 |
| 파일 → PDF로 내보내기 | 현재 메모를 PDF로 저장 |
| 보기 → 다크/라이트 모드 | 테마 전환 |
| 메모 → 메모 삭제 | 선택된 메모 삭제 (확인 없음) |
| 정렬 버튼 | 최신순 / 오래된순 / 이름순 |
| 사이드바 `›` 버튼 | 태그 필터 칩 펼치기/접기 |

---

## 13. 알려진 제약 및 개선 포인트

| 항목 | 현황 | 개선 방향 |
|------|------|----------|
| PDF 한글 | `?`로 대체됨 | TTF 폰트(나눔고딕 등) 임베딩 |
| 마크다운 표(table) | 미지원 | CommonMark 라이브러리 도입 |
| 메모 내보내기 형식 | PDF만 지원 | Markdown `.md` / TXT 추가 |
| 메모 순서 드래그 | 미지원 | LazyColumn reorder 적용 |
| 태그 전역 관리 | 메모별 독립 | 앱 단위 태그 레지스트리 |
