# Run from project root before Gradle. Use the official standalone SDK zip.
param([Parameter(Mandatory)][string]$Archive,
      [string]$Sdk = "$env:LOCALAPPDATA/Android/Sdk")
$ErrorActionPreference = 'Stop'
if (!(Test-Path app/src/main/cpp/Discord.cpp)) { throw 'Run from OCHORD project root' }
New-Item -ItemType Directory -Force output | Out-Null
$aar = "$pwd/output/discord_partner_sdk.aar"
$zip = [IO.Compression.ZipFile]::OpenRead((Resolve-Path -LiteralPath $Archive).Path)
try {
    [IO.Compression.ZipFileExtensions]::ExtractToFile(
        $zip.GetEntry("discord_social_sdk/lib/release/discord_partner_sdk.aar"), "$aar.tmp", $true)
} finally { $zip.Dispose() }
if ((Get-FileHash "$aar.tmp").Hash -ne '4001D396EE59EE5883440811C965993E63B0C4B7C0010F0D164B84E8508ED978') {
    throw 'Expected Discord SDK 1.11.25943 release AAR'
}
Move-Item -LiteralPath "$aar.tmp" -Destination $aar -Force
$lib = [IO.Compression.ZipFile]::OpenRead($aar)
try {
    foreach ($entry in $lib.Entries) {
        if ($entry.FullName -match '^jni/([a-z0-9_-]+)/libdiscord_partner_sdk\.so$') {
            [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, "$pwd/output/" + $entry.FullName.Replace('/','_'), $true)
        }
        if ($entry.Name -in 'cdiscord.h','discordpp.h') {
            [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, "$pwd/output/" + $entry.Name, $true)
        }
    }
} finally { $lib.Dispose() }
$cc="$sdk/ndk/27.0.12077973/toolchains/llvm/prebuilt/windows-x86_64/bin/clang++.exe"
foreach($target in @{'arm64-v8a'='aarch64'
'armeabi-v7a'='armv7a'
'x86'='i686'
'x86_64'='x86_64'}.GetEnumerator()){ $abi=$target.Key
New-Item -ItemType Directory -Force "output/discordNative/$abi"|Out-Null
& $cc "--target=$($target.Value)-linux-android$(if($abi -eq 'armeabi-v7a'){'eabi'})26" -std=c++17 -fPIC -shared -Os -fvisibility=hidden -static-libstdc++ -Ioutput '-Wl,-z,max-page-size=16384' '-Wl,--no-undefined' '-Wl,--exclude-libs,ALL' -s app/src/main/cpp/Discord.cpp "output/jni_${abi}_libdiscord_partner_sdk.so" -o "output/discordNative/$abi/libochord_discord.so"
if($LASTEXITCODE){throw "Discord bridge failed for $abi"}}
