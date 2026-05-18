namespace WinNotepad.Services;

public sealed class AppSettings
{
    public string Language { get; set; } = "ko-KR";
    public bool WordWrap { get; set; } = true;
    public double ZoomLevel { get; set; } = 1.0;
    public bool ShowStatusBar { get; set; } = true;
    public string FontFamily { get; set; } = "Consolas";
    public double FontSize { get; set; } = 14.0;
}

public interface ISettingsService
{
    AppSettings Load();
    void Save(AppSettings settings);
}
