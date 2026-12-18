# Start an isolated WinForms WebView2 host for the compiled POS and synthetic Tauri fixture.
param([Parameter(Mandatory=$true)][string]$SdkDirectory)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms
$env:PATH = "$SdkDirectory;$env:PATH"
foreach ($name in 'Core','WinForms') {
    Add-Type -Path (Join-Path $SdkDirectory "Microsoft.Web.WebView2.$name.dll")
}
$profile = Join-Path ([IO.Path]::GetTempPath()) ("oneqay-webview-" + [guid]::NewGuid())
$form = New-Object Windows.Forms.Form
$form.ShowInTaskbar = $false
$form.Opacity = 0
$form.ClientSize = New-Object Drawing.Size(1440,1000)
$view = New-Object Microsoft.Web.WebView2.WinForms.WebView2
$view.Dock = 'Fill'
$form.Controls.Add($view)
try {
    $options = New-Object Microsoft.Web.WebView2.WinForms.CoreWebView2CreationProperties
    $options.UserDataFolder = $profile
    $options.AdditionalBrowserArguments = '--remote-debugging-port=0 --remote-debugging-address=127.0.0.1'
    $view.CreationProperties = $options
    function Wait-ViewTask($pending) {
        while (!$pending.IsCompleted) {
            if ([DateTime]::UtcNow -gt $deadline) { throw 'WebView2 PDF timeout' }
            [Windows.Forms.Application]::DoEvents()
            Start-Sleep -Milliseconds 20
        }
        if ($pending.IsFaulted) { throw $pending.Exception }
    }
    $form.Show()
    $task = $view.EnsureCoreWebView2Async($null)
    $deadline = [DateTime]::UtcNow.AddSeconds(45)
    while (!$task.IsCompleted) {
        if ([DateTime]::UtcNow -gt $deadline) { throw 'WebView2 startup timeout' }
        [Windows.Forms.Application]::DoEvents()
        Start-Sleep -Milliseconds 25
    }
    $task.GetAwaiter().GetResult()
    Write-Output $view.CoreWebView2.Environment.BrowserVersionString
    $portFile = Get-ChildItem -LiteralPath $profile -Filter DevToolsActivePort -Recurse | Select-Object -First 1
    if (!$portFile) { throw 'WebView2 did not publish a test endpoint' }
    $env:ONEQAY_TEST_WEBVIEW_PORT = [int](Get-Content -LiteralPath $portFile.FullName -First 1)
    $env:ONEQAY_TEST_RECEIPT = Join-Path $profile "receipt.txt"
    $test = Start-Process node -ArgumentList @('tests/ui.cjs') -WorkingDirectory (Split-Path $PSScriptRoot) -NoNewWindow -PassThru
    while (!$test.HasExited) {
        [Windows.Forms.Application]::DoEvents()
        Start-Sleep -Milliseconds 10
    }
    if ($test.ExitCode -ne 0) { throw "WebView2 test failed ($($test.ExitCode))" }
    $core = $view.CoreWebView2
    $text = [IO.File]::ReadAllText($env:ONEQAY_TEST_RECEIPT)
    if (!$text.Contains('Maya Putri') -or !$text.Contains('40.000')) { throw 'Unexpected receipt content' }
    $safe = [Net.WebUtility]::HtmlEncode($text)
    $core.NavigateToString("<!doctype html><meta charset=utf-8><style>body{margin:0}pre{white-space:pre-wrap;overflow-wrap:anywhere;font:10px monospace}</style><pre id='receipt'>$safe</pre>")
    $deadline = [DateTime]::UtcNow.AddSeconds(30)
    do {
        $ready = $core.ExecuteScriptAsync("document.readyState==='complete' && !!document.querySelector('pre#receipt')")
        Wait-ViewTask $ready
    } until ($ready.Result -eq 'true')
    foreach ($mm in 58,80) {
        $settings = $core.Environment.CreatePrintSettings()
        $settings.PageWidth = $mm / 25.4
        $settings.PageHeight = 200 / 25.4
        $settings.MarginLeft = $settings.MarginRight = 0.08
        $settings.MarginTop = $settings.MarginBottom = 0.08
        $settings.ShouldPrintHeaderAndFooter = $false
        $file = Join-Path $profile "receipt-$mm.pdf"
        $print = $core.PrintToPdfAsync($file,$settings)
        Wait-ViewTask $print
        if (!$print.Result) { throw 'WebView2 PDF failure' }
        $bytes = [Text.Encoding]::ASCII.GetString([IO.File]::ReadAllBytes($file))
        $media = [regex]::Match($bytes, '/MediaBox\s*\[\s*0(?:\.0+)?\s+0(?:\.0+)?\s+([0-9.]+)')
        if (!$media.Success -or [Math]::Abs(([double]$media.Groups[1].Value * 25.4 / 72) - $mm) -gt 1) {
            throw "Incorrect page width for $mm mm"
        }
        Write-Output "WEBVIEW_RECEIPT_PDF_PASS $mm mm"
    }
} finally {
    $view.Dispose()
    $form.Dispose()
    Remove-Item Env:ONEQAY_TEST_WEBVIEW_PORT,Env:ONEQAY_TEST_RECEIPT -ErrorAction SilentlyContinue
}
