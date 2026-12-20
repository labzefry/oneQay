# Dedicated virtual printer only. Do not send raw ESC/POS to a PDF queue.
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$queue = 'Microsoft Print to PDF'
$dir = Join-Path (Split-Path $PSScriptRoot) 'test-results'
[IO.Directory]::CreateDirectory($dir) | Out-Null
$document = New-Object Drawing.Printing.PrintDocument
$font = New-Object Drawing.Font('Consolas',9)
try {
    $document.PrinterSettings.PrinterName = $queue
    if (!$document.PrinterSettings.IsValid -or $document.PrinterSettings.PrinterName -ne $queue) {
        throw 'Virtual PDF printer unavailable'
    }
    $document.PrintController = New-Object Drawing.Printing.StandardPrintController
    $document.PrinterSettings.PrintToFile = $true
    $document.add_PrintPage({
        param($sender, $page)
        $page.Graphics.DrawString("oneQay TEST $mm mm`nKopi x 2     Rp 44.000`nTOTAL        Rp 44.000`nSYNTHETIC", $font, [Drawing.Brushes]::Black, 5, 8)
        $page.HasMorePages = $false
    })
    foreach ($mm in 58,80) {
        $file = Join-Path $dir ("test-$mm-" + [guid]::NewGuid() + '.pdf')
        $document.DocumentName = "oneQay synthetic $mm mm"
        $document.DefaultPageSettings.PaperSize = New-Object Drawing.Printing.PaperSize('Receipt',([int]($mm / 25.4 * 100)),450)
        $document.PrinterSettings.PrintFileName = $file
        $document.Print()
        $pdf = [Text.Encoding]::ASCII.GetString([IO.File]::ReadAllBytes($file))
        if (!$pdf.StartsWith('%PDF-') -or !$pdf.Contains('%%EOF')) { throw 'PDF incomplete' }
        $media = [regex]::Match($pdf, '/MediaBox\s*\[([^\]]+)\]')
        if (!$media.Success) { throw 'Missing PDF media size' }
        Write-Output "VIRTUAL_SPOOL_PASS requested=$mm mm actual-points=$($media.Groups[1].Value) $file"
    }
} finally {
    $document.Dispose()
    $font.Dispose()
}
