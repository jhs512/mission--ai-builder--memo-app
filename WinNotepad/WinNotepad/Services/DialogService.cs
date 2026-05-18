using Microsoft.UI.Xaml;
using Microsoft.UI.Xaml.Controls;
using Windows.Storage.Pickers;
using WinRT.Interop;

namespace WinNotepad.Services;

public sealed class DialogService : IDialogService
{
    private readonly Window _window;
    private readonly ILocalizationService _loc;

    public DialogService(Window window, ILocalizationService loc)
    {
        _window = window;
        _loc = loc;
    }

    public async Task<string?> ShowOpenFilePickerAsync()
    {
        var picker = new FileOpenPicker();
        InitializeWithWindow.Initialize(picker, WindowNative.GetWindowHandle(_window));
        picker.FileTypeFilter.Add(".txt");
        picker.FileTypeFilter.Add("*");
        var file = await picker.PickSingleFileAsync();
        return file?.Path;
    }

    public async Task<string?> ShowSaveFilePickerAsync(string defaultName)
    {
        var picker = new FileSavePicker();
        InitializeWithWindow.Initialize(picker, WindowNative.GetWindowHandle(_window));
        picker.SuggestedFileName = Path.GetFileNameWithoutExtension(defaultName);
        picker.FileTypeChoices.Add(_loc.Language == "ko-KR" ? "텍스트 파일" : "Text Files", [".txt"]);
        picker.FileTypeChoices.Add(_loc.Language == "ko-KR" ? "모든 파일" : "All Files", ["."]);
        var file = await picker.PickSaveFileAsync();
        return file?.Path;
    }

    public async Task<UnsavedDialogResult> ShowUnsavedChangesDialogAsync(string fileName)
    {
        var dialog = new ContentDialog
        {
            Title = _loc.GetString("UnsavedTitle"),
            Content = string.Format(_loc.GetString("UnsavedMessage"), fileName),
            PrimaryButtonText = _loc.GetString("SaveButton"),
            SecondaryButtonText = _loc.GetString("DontSaveButton"),
            CloseButtonText = _loc.GetString("CancelButton"),
            DefaultButton = ContentDialogButton.Primary,
            XamlRoot = _window.Content.XamlRoot
        };

        var result = await dialog.ShowAsync();
        return result switch
        {
            ContentDialogResult.Primary => UnsavedDialogResult.Save,
            ContentDialogResult.Secondary => UnsavedDialogResult.DontSave,
            _ => UnsavedDialogResult.Cancel
        };
    }

    public async Task ShowErrorDialogAsync(string title, string message)
    {
        var dialog = new ContentDialog
        {
            Title = title,
            Content = message,
            CloseButtonText = _loc.GetString("CancelButton"),
            XamlRoot = _window.Content.XamlRoot
        };
        await dialog.ShowAsync();
    }
}
