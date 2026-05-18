namespace WinNotepad.Models;

public sealed class DocumentState
{
    public string Content { get; set; } = "";
    public string? FilePath { get; set; }
    public string FileName { get; set; } = "Untitled";
    public bool IsDirty { get; set; }
    public bool WordWrap { get; set; } = true;
    public double ZoomLevel { get; set; } = 1.0;
    public int CursorLine { get; set; } = 1;
    public int CursorColumn { get; set; } = 1;
}
