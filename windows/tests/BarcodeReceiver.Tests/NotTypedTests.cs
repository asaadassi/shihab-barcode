using System.Reflection;
using System.Text;
using BarcodeReceiver.Core;
using Xunit;

namespace BarcodeReceiver.Tests;

/// <summary>Audit fixes M-58, M-59 and L-155: a scan that is not typed is never typed in pieces, never into the
/// receiver's own window, and always has a catalogued reason.</summary>
public class NotTypedTests
{
    [Fact]
    public void A_too_long_bluetooth_scan_is_dropped_whole_and_reported_once()
    {
        var reported = new List<string>();
        var s = new ScanSplitter(reported.Add);
        var longCode = new string('7', LinkConfig.MaxScanLength + 500);
        var done = s.Add(Encoding.UTF8.GetBytes(longCode + "\n123\n"));
        Assert.Equal(["123\n"], done);                      // nothing of the long code is typed
        Assert.Single(reported);
        Assert.EndsWith("…", reported[0]);
        Assert.True(reported[0].Length <= 33);
    }

    [Fact]
    public void A_too_long_scan_split_across_chunks_stays_dropped_until_its_line_end()
    {
        var reported = new List<string>();
        var s = new ScanSplitter(reported.Add);
        Assert.Empty(s.Add(Encoding.UTF8.GetBytes(new string('1', LinkConfig.MaxScanLength + 1))));
        Assert.Empty(s.Add(Encoding.UTF8.GetBytes(new string('2', 900))));
        Assert.Equal(["9\n"], s.Add(Encoding.UTF8.GetBytes("33\n9\n")));
        Assert.Single(reported);
    }

    [Fact]
    public void The_limit_counts_the_line_end_as_on_wifi()
    {
        var reported = new List<string>();
        var s = new ScanSplitter(reported.Add);
        var fits = new string('5', LinkConfig.MaxScanLength - 1) + "\n";
        Assert.Equal([fits], s.Add(Encoding.UTF8.GetBytes(fits)));
        Assert.Empty(s.Add(Encoding.UTF8.GetBytes(new string('5', LinkConfig.MaxScanLength) + "\n")));
        Assert.Single(reported);
    }

    [Fact]
    public void Silence_ends_a_dropped_scan_without_a_line_end()
    {
        var s = new ScanSplitter(_ => { });
        s.Add(Encoding.UTF8.GetBytes(new string('1', LinkConfig.MaxScanLength + 1)));
        Assert.Null(s.Flush());
        Assert.Empty(s.Add(Encoding.UTF8.GetBytes("456")));
        Assert.Equal("456", s.Flush());
    }

    [Fact]
    public void Own_window_and_no_window_are_refused()
    {
        Assert.Equal(TypeResult.OwnWindow, KeyTyper.CheckTarget(new IntPtr(100), 42, 42));
        Assert.Equal(TypeResult.Blocked, KeyTyper.CheckTarget(IntPtr.Zero, 0, 42));
        Assert.Null(KeyTyper.CheckTarget(new IntPtr(100), 7, 42));
    }

    [Fact]
    public void Every_refusal_has_a_catalogued_code_and_a_phone_code()
    {
        Assert.Null(ReceiverErrors.Of(TypeResult.Typed));
        foreach (var r in Enum.GetValues<TypeResult>().Where(r => r != TypeResult.Typed))
        {
            var e = ReceiverErrors.Of(r);
            Assert.NotNull(e);
            Assert.StartsWith("RCV-", e!.Code);
            Assert.Matches("^[A-Z_]+$", LinkMessage.ErrorCode(r));
        }
        Assert.Equal("RCV-013", ReceiverErrors.Of(TypeResult.OwnWindow)!.Code);
        Assert.Equal("RCV-008", ReceiverErrors.Of(TypeResult.TooLong)!.Code);
        Assert.Equal("OWN_WINDOW", LinkMessage.ErrorCode(TypeResult.OwnWindow));
    }

    [Fact]
    public void Error_codes_are_unique()
    {
        var codes = typeof(ReceiverErrors).GetFields(BindingFlags.Public | BindingFlags.Static)
            .Select(f => ((ReceiverError)f.GetValue(null)!).Code).ToList();
        Assert.Equal(codes.Count, codes.Distinct().Count());
        Assert.Contains("RCV-011", codes);
        Assert.Contains("RCV-014", codes);
    }

    [Fact]
    public async Task A_refused_scan_is_reported_without_typing()
    {
        await using var queue = new TypingQueue(() => 0);
        ScanEntry? seen = null;
        queue.Typed += e => seen = e;
        var before = queue.LastScanAt;
        queue.Report("1234…", "جوال", LinkKind.Bluetooth, TypeResult.TooLong);
        Assert.NotNull(seen);
        Assert.Equal(TypeResult.TooLong, seen!.Result);
        Assert.True(queue.LastScanAt > before);
    }
}
