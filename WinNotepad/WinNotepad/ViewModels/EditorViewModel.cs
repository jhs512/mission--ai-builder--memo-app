using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;
using WinNotepad.Models;
using WinNotepad.Services;

namespace WinNotepad.ViewModels;

public partial class EditorViewModel : ObservableObject
{
    private readonly IFileService _fileService;
    private readonly IDialogService _dialogService;
    private readonly ISearchService _searchService;
    private readonly ISettingsService _settingsService;
    private readonly ILocalizationService _loc;
    private readonly DocumentState _doc = new();

    private readonly Stack<string> _undoStack = new();
    private readonly Stack<string> _redoStack = new();
    private bool _isUndoRedo;

    [ObservableProperty] private string _content = "";
    [ObservableProperty] private string _windowTitle = "";
    [ObservableProperty] private bool _wordWrap = true;
    [ObservableProperty] private double _zoomLevel = 1.0;
    [ObservableProperty] private bool _showStatusBar = true;
    [ObservableProperty] private int _cursorLine = 1;
    [ObservableProperty] private int _cursorColumn = 1;
    [ObservableProperty] private bool _showFindPanel;
    [ObservableProperty] private bool _showReplaceRow;
    [ObservableProperty] private string _findQuery = "";
    [ObservableProperty] private string _replaceText = "";
    [ObservableProperty] private bool _noMatchVisible;
    [ObservableProperty] private string _fontFamily = "Consolas";
    [ObservableProperty] private double _fontSize = 14.0;
    [ObservableProperty] private int _selectionStart;
    [ObservableProperty] private string _statusText = "줄 1, 열 1";

    public string Language => _loc.Language;

    public double EffectiveFontSize => FontSize * ZoomLevel;

    public EditorViewModel(
        IFileService fileService,
        IDialogService dialogService,
        ISearchService searchService,
        ISettingsService settingsService,
        ILocalizationService loc)
    {
        _fileService = fileService;
        _dialogService = dialogService;
        _searchService = searchService;
        _settingsService = settingsService;
        _loc = loc;

        var settings = _settingsService.Load();
        _loc.SetLanguage(settings.Language);
        _wordWrap = settings.WordWrap;
        _zoomLevel = settings.ZoomLevel;
        _showStatusBar = settings.ShowStatusBar;
        _fontFamily = settings.FontFamily;
        _fontSize = settings.FontSize;

        _doc.FileName = _loc.GetString("Untitled");
        UpdateWindowTitle();
        UpdateStatusText();
    }

    private void UpdateWindowTitle()
    {
        var dirty = _doc.IsDirty ? "* " : "";
        WindowTitle = $"{dirty}{_doc.FileName} - {_loc.GetString("AppTitle")}";
    }

    private void UpdateStatusText()
    {
        StatusText = string.Format(_loc.GetString("StatusLine"), CursorLine, CursorColumn);
    }

    partial void OnContentChanged(string value)
    {
        if (_isUndoRedo) return;
        if (_doc.Content == value) return;

        if (_undoStack.Count >= 500) _undoStack.TryPop(out _);
        _undoStack.Push(_doc.Content);
        _redoStack.Clear();

        _doc.Content = value;
        _doc.IsDirty = true;
        UpdateWindowTitle();
    }

    partial void OnZoomLevelChanged(double value)
    {
        OnPropertyChanged(nameof(EffectiveFontSize));
    }

    partial void OnFontSizeChanged(double value)
    {
        OnPropertyChanged(nameof(EffectiveFontSize));
    }

    partial void OnCursorLineChanged(int value) => UpdateStatusText();
    partial void OnCursorColumnChanged(int value) => UpdateStatusText();

    // ── File ──────────────────────────────────────────────────────────────────

    [RelayCommand]
    private async Task NewAsync()
    {
        if (!await CheckUnsavedAsync()) return;
        _doc.Content = "";
        _doc.FilePath = null;
        _doc.FileName = _loc.GetString("Untitled");
        _doc.IsDirty = false;
        _undoStack.Clear();
        _redoStack.Clear();
        _isUndoRedo = true;
        Content = "";
        _isUndoRedo = false;
        UpdateWindowTitle();
    }

    [RelayCommand]
    private async Task OpenAsync()
    {
        if (!await CheckUnsavedAsync()) return;
        var path = await _dialogService.ShowOpenFilePickerAsync();
        if (path is null) return;
        try
        {
            var text = await _fileService.ReadAsync(path);
            _doc.Content = text;
            _doc.FilePath = path;
            _doc.FileName = Path.GetFileName(path);
            _doc.IsDirty = false;
            _undoStack.Clear();
            _redoStack.Clear();
            _isUndoRedo = true;
            Content = text;
            _isUndoRedo = false;
            UpdateWindowTitle();
        }
        catch (Exception ex)
        {
            await _dialogService.ShowErrorDialogAsync(
                _loc.GetString("OpenErrorTitle"),
                string.Format(_loc.GetString("OpenErrorMessage"), ex.Message));
        }
    }

    [RelayCommand]
    private async Task SaveAsync()
    {
        if (_doc.FilePath is not null)
            await SaveToPathAsync(_doc.FilePath);
        else
            await SaveAsAsync();
    }

    [RelayCommand]
    private async Task SaveAsAsync()
    {
        var path = await _dialogService.ShowSaveFilePickerAsync(_doc.FileName);
        if (path is null) return;
        await SaveToPathAsync(path);
    }

    private async Task SaveToPathAsync(string path)
    {
        try
        {
            await _fileService.WriteAsync(path, _doc.Content);
            _doc.FilePath = path;
            _doc.FileName = Path.GetFileName(path);
            _doc.IsDirty = false;
            UpdateWindowTitle();
        }
        catch (Exception ex)
        {
            await _dialogService.ShowErrorDialogAsync(
                _loc.GetString("SaveErrorTitle"),
                string.Format(_loc.GetString("SaveErrorMessage"), ex.Message));
        }
    }

    public async Task<bool> TryExitAsync()
    {
        if (!await CheckUnsavedAsync()) return false;
        PersistSettings();
        return true;
    }

    private async Task<bool> CheckUnsavedAsync()
    {
        if (!_doc.IsDirty) return true;
        var result = await _dialogService.ShowUnsavedChangesDialogAsync(_doc.FileName);
        return result switch
        {
            UnsavedDialogResult.Save => await TrySaveForContinueAsync(),
            UnsavedDialogResult.DontSave => true,
            _ => false
        };
    }

    private async Task<bool> TrySaveForContinueAsync()
    {
        if (_doc.FilePath is not null)
        {
            await SaveToPathAsync(_doc.FilePath);
            return true;
        }
        var path = await _dialogService.ShowSaveFilePickerAsync(_doc.FileName);
        if (path is null) return false;
        await SaveToPathAsync(path);
        return true;
    }

    // ── Edit ──────────────────────────────────────────────────────────────────

    [RelayCommand]
    private void Undo()
    {
        if (_undoStack.Count == 0) return;
        _isUndoRedo = true;
        _redoStack.Push(_doc.Content);
        var prev = _undoStack.Pop();
        _doc.Content = prev;
        Content = prev;
        _isUndoRedo = false;
    }

    [RelayCommand]
    private void Redo()
    {
        if (_redoStack.Count == 0) return;
        _isUndoRedo = true;
        _undoStack.Push(_doc.Content);
        var next = _redoStack.Pop();
        _doc.Content = next;
        Content = next;
        _isUndoRedo = false;
    }

    [RelayCommand]
    private void InsertDateTime()
    {
        var dt = DateTime.Now.ToString("yyyy-MM-dd HH:mm:ss");
        var pos = Math.Clamp(SelectionStart, 0, Content.Length);
        Content = Content[..pos] + dt + Content[pos..];
    }

    // ── Search ────────────────────────────────────────────────────────────────

    [RelayCommand]
    private void ShowFind()
    {
        ShowFindPanel = true;
        ShowReplaceRow = false;
        FindPanelOpened?.Invoke();
    }

    [RelayCommand]
    private void ShowReplace()
    {
        ShowFindPanel = true;
        ShowReplaceRow = true;
        FindPanelOpened?.Invoke();
    }

    [RelayCommand]
    private void HideFind()
    {
        ShowFindPanel = false;
        NoMatchVisible = false;
    }

    [RelayCommand]
    private void FindNext()
    {
        var searchFrom = SelectionStart + (ShowFindPanel ? FindQuery.Length : 0);
        var result = _searchService.FindNext(_doc.Content, FindQuery, searchFrom);
        if (result is not null)
        {
            NoMatchVisible = false;
            SelectionStart = result.Index;
            SearchResultFound?.Invoke(result.Index, result.Length);
        }
        else
        {
            NoMatchVisible = !string.IsNullOrEmpty(FindQuery);
        }
    }

    [RelayCommand]
    private void FindPrevious()
    {
        var result = _searchService.FindPrevious(_doc.Content, FindQuery, SelectionStart);
        if (result is not null)
        {
            NoMatchVisible = false;
            SelectionStart = result.Index;
            SearchResultFound?.Invoke(result.Index, result.Length);
        }
        else
        {
            NoMatchVisible = !string.IsNullOrEmpty(FindQuery);
        }
    }

    [RelayCommand]
    private void ReplaceOne()
    {
        var result = _searchService.FindNext(_doc.Content, FindQuery, SelectionStart, false);
        if (result is null)
        {
            NoMatchVisible = !string.IsNullOrEmpty(FindQuery);
            return;
        }
        NoMatchVisible = false;
        var newContent = _doc.Content[..result.Index] + ReplaceText + _doc.Content[(result.Index + result.Length)..];
        Content = newContent;
        SelectionStart = result.Index + ReplaceText.Length;
    }

    [RelayCommand]
    private void ReplaceAll()
    {
        var (newText, _) = _searchService.ReplaceAll(_doc.Content, FindQuery, ReplaceText);
        Content = newText;
    }

    // ── Format / View ─────────────────────────────────────────────────────────

    [RelayCommand]
    private void ToggleWordWrap()
    {
        WordWrap = !WordWrap;
        PersistSettings();
    }

    [RelayCommand]
    private void ZoomIn()
    {
        ZoomLevel = Math.Round(Math.Min(5.0, ZoomLevel + 0.1), 2);
        PersistSettings();
    }

    [RelayCommand]
    private void ZoomOut()
    {
        ZoomLevel = Math.Round(Math.Max(0.2, ZoomLevel - 0.1), 2);
        PersistSettings();
    }

    [RelayCommand]
    private void ResetZoom()
    {
        ZoomLevel = 1.0;
        PersistSettings();
    }

    [RelayCommand]
    private void ToggleStatusBar()
    {
        ShowStatusBar = !ShowStatusBar;
        PersistSettings();
    }

    // ── Language ──────────────────────────────────────────────────────────────

    [RelayCommand]
    private void SetKorean() => ApplyLanguage("ko-KR");

    [RelayCommand]
    private void SetEnglish() => ApplyLanguage("en-US");

    private void ApplyLanguage(string lang)
    {
        _loc.SetLanguage(lang);
        if (_doc.FilePath is null)
            _doc.FileName = _loc.GetString("Untitled");
        OnPropertyChanged(nameof(Language));
        UpdateWindowTitle();
        UpdateStatusText();
        PersistSettings();
        LanguageChanged?.Invoke();
    }

    // ── Public helpers ────────────────────────────────────────────────────────

    public void UpdateCursorPosition(int line, int column)
    {
        CursorLine = line;
        CursorColumn = column;
    }

    private void PersistSettings()
    {
        _settingsService.Save(new AppSettings
        {
            Language = _loc.Language,
            WordWrap = WordWrap,
            ZoomLevel = ZoomLevel,
            ShowStatusBar = ShowStatusBar,
            FontFamily = FontFamily,
            FontSize = FontSize
        });
    }

    // ── Events to view ────────────────────────────────────────────────────────

    public event Action<int, int>? SearchResultFound;
    public event Action? LanguageChanged;
    public event Action? FindPanelOpened;
}
