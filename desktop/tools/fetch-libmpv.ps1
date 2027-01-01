param(
    [string]$OutDir = (Join-Path $PSScriptRoot '..\native\win-x64')
)
$ErrorActionPreference = 'Stop'
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

Write-Host "Fetching latest libmpv dev x86_64 release metadata from shinchiro/mpv-winbuild-cmake..."
$release = Invoke-RestMethod -Uri 'https://api.github.com/repos/shinchiro/mpv-winbuild-cmake/releases/latest' -Headers @{ 'User-Agent' = 'OCHORD-Desktop' }
$asset = $release.assets | Where-Object { $_.name -match '^mpv-dev-x86_64-.*\.7z$' -and $_.name -notmatch 'v3' } | Select-Object -First 1
if (-not $asset) { throw "No mpv-dev-x86_64 .7z asset found in $($release.tag_name)" }

$tmp = Join-Path ([System.IO.Path]::GetTempPath()) $asset.name
Write-Host "Downloading $($asset.name) ($([Math]::Round($asset.size / 1MB, 1)) MB)..."
Invoke-WebRequest -Uri $asset.browser_download_url -OutFile $tmp

$sevenZip = Get-Command 7z -ErrorAction SilentlyContinue
if (-not $sevenZip) {
    Write-Warning "7z is not installed on PATH. Extract libmpv-2.dll from '$tmp' into '$OutDir'."
    exit 0
}
& 7z e $tmp 'libmpv-2.dll' "-o$OutDir" -y | Out-Null
Remove-Item -LiteralPath $tmp -Force
Write-Host "Installed libmpv-2.dll to $OutDir"
