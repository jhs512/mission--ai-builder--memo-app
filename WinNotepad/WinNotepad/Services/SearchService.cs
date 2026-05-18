namespace WinNotepad.Services;

public sealed class SearchService : ISearchService
{
    public SearchResult? FindNext(string text, string query, int startIndex, bool wrapAround = true)
    {
        if (string.IsNullOrEmpty(query) || string.IsNullOrEmpty(text)) return null;

        var idx = text.IndexOf(query, startIndex, StringComparison.OrdinalIgnoreCase);
        if (idx < 0 && wrapAround)
            idx = text.IndexOf(query, 0, StringComparison.OrdinalIgnoreCase);

        return idx >= 0 ? new SearchResult(idx, query.Length) : null;
    }

    public SearchResult? FindPrevious(string text, string query, int startIndex, bool wrapAround = true)
    {
        if (string.IsNullOrEmpty(query) || string.IsNullOrEmpty(text)) return null;

        var searchFrom = Math.Max(0, startIndex - 1);
        var idx = text.LastIndexOf(query, searchFrom, StringComparison.OrdinalIgnoreCase);
        if (idx < 0 && wrapAround)
            idx = text.LastIndexOf(query, text.Length - 1, StringComparison.OrdinalIgnoreCase);

        return idx >= 0 ? new SearchResult(idx, query.Length) : null;
    }

    public (string NewText, int Count) ReplaceAll(string text, string query, string replacement)
    {
        if (string.IsNullOrEmpty(query)) return (text, 0);

        var count = 0;
        var idx = 0;
        while ((idx = text.IndexOf(query, idx, StringComparison.OrdinalIgnoreCase)) >= 0)
        {
            count++;
            idx += query.Length;
        }

        var newText = text.Replace(query, replacement, StringComparison.OrdinalIgnoreCase);
        return (newText, count);
    }
}
