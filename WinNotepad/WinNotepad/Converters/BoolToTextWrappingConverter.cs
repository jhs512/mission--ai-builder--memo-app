using Microsoft.UI.Xaml;
using Microsoft.UI.Xaml.Data;

namespace WinNotepad.Converters;

public sealed class BoolToTextWrappingConverter : IValueConverter
{
    public object Convert(object value, Type targetType, object parameter, string language) =>
        value is true ? TextWrapping.Wrap : TextWrapping.NoWrap;

    public object ConvertBack(object value, Type targetType, object parameter, string language) =>
        value is TextWrapping.Wrap;
}
