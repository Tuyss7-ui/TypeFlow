using System.Globalization;
using System.Windows;
using System.Windows.Controls;

namespace TypeFlow.Desktop;

public partial class MainWindow : Window
{
    public MainWindow()
    {
        InitializeComponent();
        RefreshSummary();
    }

    private void Editor_TextChanged(object sender, TextChangedEventArgs e)
    {
        RefreshSummary();
        StatusText.Text = string.IsNullOrEmpty(Editor.Text) ? "Siap digunakan" : "Draft berada sementara di memori";
    }

    private void DelaySlider_ValueChanged(object sender, RoutedPropertyChangedEventArgs<double> e)
    {
        if (DelayValue is null || Editor is null)
            return;

        DelayValue.Text = $"{(int)DelaySlider.Value} ms";
        RefreshSummary();
    }

    private void RefreshSummary()
    {
        if (Editor is null || CharacterCount is null)
            return;

        var count = CountTextElements(Editor.Text);
        CharacterCount.Text = $"{count:N0} karakter";

        var estimatedMilliseconds = (long)count * (long)DelaySlider.Value;
        var estimate = TimeSpan.FromMilliseconds(estimatedMilliseconds);
        StatusText.Text = count == 0
            ? "Siap digunakan"
            : $"Estimasi berdasarkan interval: {FormatDuration(estimate)}";
    }

    private static int CountTextElements(string value)
    {
        var enumerator = StringInfo.GetTextElementEnumerator(value);
        var count = 0;
        while (enumerator.MoveNext())
            count++;

        return count;
    }

    private static string FormatDuration(TimeSpan duration)
    {
        if (duration.TotalHours >= 1)
            return $"{(int)duration.TotalHours} jam {duration.Minutes} menit";
        if (duration.TotalMinutes >= 1)
            return $"{(int)duration.TotalMinutes} menit {duration.Seconds} detik";
        return $"{Math.Ceiling(duration.TotalSeconds):0} detik";
    }

    private void Clear_Click(object sender, RoutedEventArgs e)
    {
        Editor.Clear();
        StatusText.Text = "Teks dibersihkan";
        Editor.Focus();
    }

    private void Copy_Click(object sender, RoutedEventArgs e)
    {
        if (string.IsNullOrEmpty(Editor.Text))
        {
            StatusText.Text = "Tidak ada teks untuk disalin";
            return;
        }

        try
        {
            Clipboard.SetText(Editor.Text);
            StatusText.Text = "Teks berhasil disalin ke clipboard";
        }
        catch (System.Runtime.InteropServices.ExternalException)
        {
            StatusText.Text = "Clipboard sedang digunakan aplikasi lain. Coba lagi.";
        }
    }
}
