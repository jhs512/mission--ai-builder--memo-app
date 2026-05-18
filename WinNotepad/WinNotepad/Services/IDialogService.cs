namespace WinNotepad.Services;

public enum UnsavedDialogResult { Save, DontSave, Cancel }

public interface IDialogService
{
    Task<string?> ShowOpenFilePickerAsync();
    Task<string?> ShowSaveFilePickerAsync(string defaultName);
    Task<UnsavedDialogResult> ShowUnsavedChangesDialogAsync(string fileName);
    Task ShowErrorDialogAsync(string title, string message);
}
