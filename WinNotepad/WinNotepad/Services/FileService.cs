namespace WinNotepad.Services;

public sealed class FileService : IFileService
{
    public async Task<string> ReadAsync(string path) =>
        await File.ReadAllTextAsync(path, System.Text.Encoding.UTF8);

    public async Task WriteAsync(string path, string content) =>
        await File.WriteAllTextAsync(path, content, System.Text.Encoding.UTF8);
}
