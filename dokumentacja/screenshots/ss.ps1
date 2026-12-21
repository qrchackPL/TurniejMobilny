
param(
    [Parameter(Mandatory = $true)]
    [string]$Name
)

$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$folder = "$PSScriptRoot"

New-Item -ItemType Directory -Force $folder | Out-Null

$path = Join-Path $folder "$Name.png"

& $adb shell screencap -p /sdcard/screen.png
& $adb pull /sdcard/screen.png $path

Write-Host "Zapisano zrzut: $path" -ForegroundColor Green
