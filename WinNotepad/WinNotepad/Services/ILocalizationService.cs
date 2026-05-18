namespace WinNotepad.Services;

public interface ILocalizationService
{
    string Language { get; }
    string GetString(string key);
    void SetLanguage(string language);
}
