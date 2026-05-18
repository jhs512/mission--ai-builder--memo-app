namespace WinNotepad.Services;

public sealed class LocalizationService : ILocalizationService
{
    private static readonly Dictionary<string, Dictionary<string, string>> Strings = new()
    {
        ["ko-KR"] = new()
        {
            ["AppTitle"] = "메모장",
            ["Untitled"] = "제목 없음",
            ["MenuFile"] = "파일(F)",
            ["MenuNew"] = "새로 만들기",
            ["MenuOpen"] = "열기...",
            ["MenuSave"] = "저장",
            ["MenuSaveAs"] = "다른 이름으로 저장...",
            ["MenuExit"] = "종료",
            ["MenuEdit"] = "편집(E)",
            ["MenuUndo"] = "실행 취소",
            ["MenuRedo"] = "다시 실행",
            ["MenuCut"] = "잘라내기",
            ["MenuCopy"] = "복사",
            ["MenuPaste"] = "붙여넣기",
            ["MenuDelete"] = "삭제",
            ["MenuSelectAll"] = "모두 선택",
            ["MenuInsertDateTime"] = "날짜/시간 삽입",
            ["MenuSearch"] = "검색(S)",
            ["MenuFind"] = "찾기...",
            ["MenuReplace"] = "바꾸기...",
            ["MenuFormat"] = "서식(O)",
            ["MenuWordWrap"] = "자동 줄 바꿈",
            ["MenuFont"] = "글꼴...",
            ["MenuView"] = "보기(V)",
            ["MenuZoomIn"] = "확대",
            ["MenuZoomOut"] = "축소",
            ["MenuResetZoom"] = "기본 확대/축소 복원",
            ["MenuStatusBar"] = "상태 표시줄",
            ["MenuLanguage"] = "언어(L)",
            ["MenuKorean"] = "한국어",
            ["MenuEnglish"] = "English",
            ["FindLabel"] = "찾기:",
            ["ReplaceLabel"] = "바꾸기:",
            ["FindNext"] = "다음 찾기",
            ["FindPrev"] = "이전 찾기",
            ["ReplaceOne"] = "바꾸기",
            ["ReplaceAll"] = "모두 바꾸기",
            ["ClosePanel"] = "닫기",
            ["NoMatch"] = "찾을 수 없습니다.",
            ["StatusLine"] = "줄 {0}, 열 {1}",
            ["UnsavedTitle"] = "저장하지 않은 변경 사항",
            ["UnsavedMessage"] = "{0}의 변경 내용을 저장하겠습니까?",
            ["SaveButton"] = "저장",
            ["DontSaveButton"] = "저장 안 함",
            ["CancelButton"] = "취소",
            ["OpenErrorTitle"] = "파일 열기 오류",
            ["OpenErrorMessage"] = "파일을 열 수 없습니다: {0}",
            ["SaveErrorTitle"] = "파일 저장 오류",
            ["SaveErrorMessage"] = "파일을 저장할 수 없습니다: {0}",
        },
        ["en-US"] = new()
        {
            ["AppTitle"] = "Notepad",
            ["Untitled"] = "Untitled",
            ["MenuFile"] = "File",
            ["MenuNew"] = "New",
            ["MenuOpen"] = "Open...",
            ["MenuSave"] = "Save",
            ["MenuSaveAs"] = "Save As...",
            ["MenuExit"] = "Exit",
            ["MenuEdit"] = "Edit",
            ["MenuUndo"] = "Undo",
            ["MenuRedo"] = "Redo",
            ["MenuCut"] = "Cut",
            ["MenuCopy"] = "Copy",
            ["MenuPaste"] = "Paste",
            ["MenuDelete"] = "Delete",
            ["MenuSelectAll"] = "Select All",
            ["MenuInsertDateTime"] = "Insert Date/Time",
            ["MenuSearch"] = "Search",
            ["MenuFind"] = "Find...",
            ["MenuReplace"] = "Replace...",
            ["MenuFormat"] = "Format",
            ["MenuWordWrap"] = "Word Wrap",
            ["MenuFont"] = "Font...",
            ["MenuView"] = "View",
            ["MenuZoomIn"] = "Zoom In",
            ["MenuZoomOut"] = "Zoom Out",
            ["MenuResetZoom"] = "Restore Default Zoom",
            ["MenuStatusBar"] = "Status Bar",
            ["MenuLanguage"] = "Language",
            ["MenuKorean"] = "한국어",
            ["MenuEnglish"] = "English",
            ["FindLabel"] = "Find:",
            ["ReplaceLabel"] = "Replace:",
            ["FindNext"] = "Find Next",
            ["FindPrev"] = "Find Previous",
            ["ReplaceOne"] = "Replace",
            ["ReplaceAll"] = "Replace All",
            ["ClosePanel"] = "Close",
            ["NoMatch"] = "Cannot find the specified text.",
            ["StatusLine"] = "Ln {0}, Col {1}",
            ["UnsavedTitle"] = "Unsaved Changes",
            ["UnsavedMessage"] = "Do you want to save changes to {0}?",
            ["SaveButton"] = "Save",
            ["DontSaveButton"] = "Don't Save",
            ["CancelButton"] = "Cancel",
            ["OpenErrorTitle"] = "Open Error",
            ["OpenErrorMessage"] = "Cannot open file: {0}",
            ["SaveErrorTitle"] = "Save Error",
            ["SaveErrorMessage"] = "Cannot save file: {0}",
        }
    };

    private string _language = "ko-KR";

    public string Language => _language;

    public string GetString(string key) =>
        Strings.TryGetValue(_language, out var dict) && dict.TryGetValue(key, out var val)
            ? val
            : key;

    public void SetLanguage(string language)
    {
        if (Strings.ContainsKey(language))
            _language = language;
    }
}
