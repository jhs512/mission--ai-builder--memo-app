using Microsoft.UI.Xaml;
using Microsoft.UI.Xaml.Controls;
using Microsoft.UI.Xaml.Input;
using Windows.ApplicationModel.DataTransfer;
using WinNotepad.Services;
using WinNotepad.ViewModels;

namespace WinNotepad;

public sealed partial class MainWindow : Window
{
    public EditorViewModel ViewModel { get; }

    private readonly ILocalizationService _loc;
    private bool _closingConfirmed;

    public MainWindow()
    {
        _loc = new LocalizationService();
        var settings = new SettingsService();
        _loc.SetLanguage(settings.Load().Language);

        ViewModel = new EditorViewModel(
            new FileService(),
            new DialogService(this, _loc),
            new SearchService(),
            settings,
            _loc);

        InitializeComponent();

        Title = ViewModel.WindowTitle;
        ViewModel.PropertyChanged += (_, e) =>
        {
            if (e.PropertyName == nameof(ViewModel.WindowTitle))
                Title = ViewModel.WindowTitle;
        };

        ViewModel.SearchResultFound += (index, length) =>
        {
            Editor.SelectionStart = index;
            Editor.SelectionLength = length;
            Editor.Focus(FocusState.Programmatic);
        };

        ViewModel.FindPanelOpened += () =>
        {
            FindTextBox.Focus(FocusState.Programmatic);
            FindTextBox.SelectAll();
        };

        ViewModel.LanguageChanged += RefreshMenuLabels;

        Closed += async (_, e) =>
        {
            if (_closingConfirmed) return;
            e.Handled = true;
            var canExit = await ViewModel.TryExitAsync();
            if (canExit)
            {
                _closingConfirmed = true;
                Close();
            }
        };
    }

    // ── Keyboard Accelerator Handlers ─────────────────────────────────────────

    private void OnUndoAccelerator(KeyboardAccelerator sender, KeyboardAcceleratorInvokedEventArgs e)
    {
        ViewModel.UndoCommand.Execute(null);
        e.Handled = true;
    }

    private void OnRedoAccelerator(KeyboardAccelerator sender, KeyboardAcceleratorInvokedEventArgs e)
    {
        ViewModel.RedoCommand.Execute(null);
        e.Handled = true;
    }

    private void OnFindAccelerator(KeyboardAccelerator sender, KeyboardAcceleratorInvokedEventArgs e)
    {
        ViewModel.ShowFindCommand.Execute(null);
        e.Handled = true;
    }

    private void OnReplaceAccelerator(KeyboardAccelerator sender, KeyboardAcceleratorInvokedEventArgs e)
    {
        ViewModel.ShowReplaceCommand.Execute(null);
        e.Handled = true;
    }

    private void OnFindNextAccelerator(KeyboardAccelerator sender, KeyboardAcceleratorInvokedEventArgs e)
    {
        ViewModel.FindNextCommand.Execute(null);
        e.Handled = true;
    }

    private void OnFindPrevAccelerator(KeyboardAccelerator sender, KeyboardAcceleratorInvokedEventArgs e)
    {
        ViewModel.FindPreviousCommand.Execute(null);
        e.Handled = true;
    }

    private void OnZoomInAccelerator(KeyboardAccelerator sender, KeyboardAcceleratorInvokedEventArgs e)
    {
        ViewModel.ZoomInCommand.Execute(null);
        e.Handled = true;
    }

    private void OnZoomOutAccelerator(KeyboardAccelerator sender, KeyboardAcceleratorInvokedEventArgs e)
    {
        ViewModel.ZoomOutCommand.Execute(null);
        e.Handled = true;
    }

    private void OnResetZoomAccelerator(KeyboardAccelerator sender, KeyboardAcceleratorInvokedEventArgs e)
    {
        ViewModel.ResetZoomCommand.Execute(null);
        e.Handled = true;
    }

    // ── Menu Click Handlers ───────────────────────────────────────────────────

    private void ExitMenuItem_Click(object sender, RoutedEventArgs e) =>
        Close(); // triggers Closed event which calls TryExitAsync

    private void CutMenuItem_Click(object sender, RoutedEventArgs e)
    {
        if (string.IsNullOrEmpty(Editor.SelectedText)) return;
        var dp = new DataPackage();
        dp.SetText(Editor.SelectedText);
        Clipboard.SetContent(dp);
        Editor.SelectedText = "";
    }

    private void CopyMenuItem_Click(object sender, RoutedEventArgs e)
    {
        if (string.IsNullOrEmpty(Editor.SelectedText)) return;
        var dp = new DataPackage();
        dp.SetText(Editor.SelectedText);
        Clipboard.SetContent(dp);
    }

    private async void PasteMenuItem_Click(object sender, RoutedEventArgs e)
    {
        var view = Clipboard.GetContent();
        if (!view.Contains(StandardDataFormats.Text)) return;
        var text = await view.GetTextAsync();
        Editor.SelectedText = text;
    }

    private void DeleteMenuItem_Click(object sender, RoutedEventArgs e)
    {
        if (!string.IsNullOrEmpty(Editor.SelectedText))
            Editor.SelectedText = "";
    }

    private void SelectAllMenuItem_Click(object sender, RoutedEventArgs e)
    {
        Editor.Focus(FocusState.Programmatic);
        Editor.SelectAll();
    }

    private void WordWrapMenuItem_Click(object sender, RoutedEventArgs e) =>
        ViewModel.ToggleWordWrapCommand.Execute(null);

    private void StatusBarMenuItem_Click(object sender, RoutedEventArgs e) =>
        ViewModel.ToggleStatusBarCommand.Execute(null);

    // ── Editor Selection Tracking ─────────────────────────────────────────────

    private void Editor_SelectionChanged(object sender, RoutedEventArgs e)
    {
        var pos = Editor.SelectionStart;
        var text = Editor.Text;
        if (string.IsNullOrEmpty(text))
        {
            ViewModel.UpdateCursorPosition(1, 1);
            ViewModel.SelectionStart = 0;
            return;
        }

        var safePos = Math.Min(pos, text.Length);
        var before = text[..safePos];
        var line = before.Count(c => c == '\n') + 1;
        var lastNl = before.LastIndexOf('\n');
        var col = lastNl < 0 ? safePos + 1 : safePos - lastNl;

        ViewModel.UpdateCursorPosition(line, col);
        ViewModel.SelectionStart = pos;
    }

    // ── Find Panel Enter Key ──────────────────────────────────────────────────

    private void FindTextBox_KeyDown(object sender, KeyRoutedEventArgs e)
    {
        if (e.Key == Windows.System.VirtualKey.Enter)
        {
            ViewModel.FindNextCommand.Execute(null);
            e.Handled = true;
        }
        else if (e.Key == Windows.System.VirtualKey.Escape)
        {
            ViewModel.HideFindCommand.Execute(null);
            Editor.Focus(FocusState.Programmatic);
            e.Handled = true;
        }
    }

    // ── Language change: refresh localizable UI strings ──────────────────────

    private void RefreshMenuLabels()
    {
        var l = _loc;
        FileMenu.Title = l.GetString("MenuFile");
        NewMenuItem.Text = l.GetString("MenuNew");
        OpenMenuItem.Text = l.GetString("MenuOpen");
        SaveMenuItem.Text = l.GetString("MenuSave");
        SaveAsMenuItem.Text = l.GetString("MenuSaveAs");
        ExitMenuItem.Text = l.GetString("MenuExit");

        EditMenu.Title = l.GetString("MenuEdit");
        UndoMenuItem.Text = l.GetString("MenuUndo");
        RedoMenuItem.Text = l.GetString("MenuRedo");
        CutMenuItem.Text = l.GetString("MenuCut");
        CopyMenuItem.Text = l.GetString("MenuCopy");
        PasteMenuItem.Text = l.GetString("MenuPaste");
        DeleteMenuItem.Text = l.GetString("MenuDelete");
        SelectAllMenuItem.Text = l.GetString("MenuSelectAll");
        InsertDateTimeMenuItem.Text = l.GetString("MenuInsertDateTime");

        SearchMenu.Title = l.GetString("MenuSearch");
        FindMenuItem.Text = l.GetString("MenuFind");
        ReplaceMenuItem.Text = l.GetString("MenuReplace");

        FormatMenu.Title = l.GetString("MenuFormat");
        WordWrapMenuItem.Text = l.GetString("MenuWordWrap");

        ViewMenu.Title = l.GetString("MenuView");
        ZoomInMenuItem.Text = l.GetString("MenuZoomIn");
        ZoomOutMenuItem.Text = l.GetString("MenuZoomOut");
        ResetZoomMenuItem.Text = l.GetString("MenuResetZoom");
        StatusBarMenuItem.Text = l.GetString("MenuStatusBar");

        LanguageMenu.Title = l.GetString("MenuLanguage");

        FindLabel.Text = l.GetString("FindLabel");
        ReplaceLabel.Text = l.GetString("ReplaceLabel");
        FindPrevButton.Content = l.GetString("FindPrev");
        FindNextButton.Content = l.GetString("FindNext");
        ReplaceOneButton.Content = l.GetString("ReplaceOne");
        ReplaceAllButton.Content = l.GetString("ReplaceAll");
        ClosePanelButton.Content = l.GetString("ClosePanel");
        NoMatchText.Text = l.GetString("NoMatch");
    }
}
