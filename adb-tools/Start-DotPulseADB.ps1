param(
    [string]$Code,
    [string]$Serial,
    [switch]$Detached
)
$ErrorActionPreference = "Stop"
if (-not (Get-Command adb -ErrorAction SilentlyContinue)) {
    throw "ADB not on PATH. Install official Android Platform Tools first."
}
if (-not $Code) { $Code = Read-Host "Kode 12 karakter dari Dot Pulse (Aktifkan ADB)" }
$Code = $Code.Trim().ToUpperInvariant()
if ($Code -notmatch '^[0-9A-F]{12}$') { throw "Kode sesi tidak valid." }
$selector = @()
if ($Serial) { $selector = @("-s", $Serial) }
& adb @selector get-state
if ($LASTEXITCODE -ne 0) { throw "ADB device belum terhubung/unauthorized. Jalankan adb devices." }
& adb @selector push (Join-Path $PSScriptRoot "dotpulse-adb.sh") /data/local/tmp/dotpulse-adb.sh
if ($LASTEXITCODE -ne 0) { throw "Gagal mengirim collector." }
if ($Detached) {
    Write-Host "Memulai sesi terpisah (Android dapat menghentikannya saat disconnect). Hentikan dari Dot Pulse."
    & adb @selector shell "nohup sh /data/local/tmp/dotpulse-adb.sh $Code >/data/local/tmp/dotpulse-adb.log 2>&1 </dev/null &"
} else {
    Write-Host "Monitoring berjalan. Buka Dot Pulse. Ctrl+C atau Hentikan ADB untuk berhenti."
    & adb @selector shell sh /data/local/tmp/dotpulse-adb.sh $Code
}
