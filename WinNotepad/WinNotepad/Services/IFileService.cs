namespace WinNotepad.Services;

public interface IFileService
{
    Task<string> ReadAsync(string path);
    Task WriteAsync(string path, string content);
}
