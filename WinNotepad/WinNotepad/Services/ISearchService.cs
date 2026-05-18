namespace WinNotepad.Services;

public sealed record SearchResult(int Index, int Length);

public interface ISearchService
{
    SearchResult? FindNext(string text, string query, int startIndex, bool wrapAround = true);
    SearchResult? FindPrevious(string text, string query, int startIndex, bool wrapAround = true);
    (string NewText, int Count) ReplaceAll(string text, string query, string replacement);
}
