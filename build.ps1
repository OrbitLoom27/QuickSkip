# PowerShell 7 on Windows, JDK 17/21, Android SDK platform 36 and Build Tools 36.
param(
    [string]$PlatformJar = "$env:ANDROID_HOME\platforms\android-36\android.jar",
    [string]$Tools = "$env:ANDROID_HOME\build-tools\36.0.0",
    [string]$Project = $PSScriptRoot,
    [string]$Build = "$PSScriptRoot\build"
)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$java = "$env:JAVA_HOME\bin"
$stage = Join-Path $Build ([guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path "$stage\gen","$stage\dex","$stage\classes" -Force | Out-Null
$resources = @()
if (Test-Path -LiteralPath "$Project\res") {
    & "$Tools\aapt2.exe" compile --dir "$Project\res" -o "$stage\res.zip"
    $resources = @("$stage\res.zip")
}
& "$Tools\aapt2.exe" link --manifest "$Project\AndroidManifest.xml" -I $PlatformJar --java "$stage\gen" -o "$stage\base.apk" @resources
$sources = (Get-ChildItem -LiteralPath "$Project\src","$stage\gen" -Recurse -Filter '*.java').FullName
& "$java\javac.exe" '-J-Duser.language=en' --release 8 -Xlint:-options -encoding UTF-8 -cp $PlatformJar -d "$stage\classes" $sources
& "$java\jar.exe" cf "$stage\classes.jar" -C "$stage\classes" .
& "$java\java.exe" -Xmx384m -cp "$Tools\lib\d8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib $PlatformJar --output "$stage\dex" "$stage\classes.jar"
& "$java\jar.exe" uf "$stage\base.apk" -C "$stage\dex" classes.dex
& "$Tools\zipalign.exe" -p 4 "$stage\base.apk" "$stage\aligned.apk"

# The default local signing identity is bound to this Windows account via DPAPI.
$key = "$Build\local.p12"
$secret = "$Build\local.credential"
try {
    if (!(Test-Path -LiteralPath $key)) {
        $env:QUICKSKIP_LOCAL_PASS = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
        ConvertTo-SecureString $env:QUICKSKIP_LOCAL_PASS -AsPlainText -Force | ConvertFrom-SecureString | Set-Content -LiteralPath $secret
        & "$java\keytool.exe" '-J-Duser.language=en' -genkeypair -alias local -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Local Android Build' -keystore $key -storetype PKCS12 -storepass:env QUICKSKIP_LOCAL_PASS -noprompt
    } else {
        $secure = Get-Content -LiteralPath $secret | ConvertTo-SecureString
        $env:QUICKSKIP_LOCAL_PASS = [System.Net.NetworkCredential]::new('', $secure).Password
    }
    & "$java\java.exe" -jar "$Tools\lib\apksigner.jar" sign --ks $key --ks-pass env:QUICKSKIP_LOCAL_PASS --v4-signing-enabled false --out "$stage\app.apk" "$stage\aligned.apk"
} finally {
    $env:QUICKSKIP_LOCAL_PASS = $null
}
& "$java\java.exe" -jar "$Tools\lib\apksigner.jar" verify --verbose "$stage\app.apk"
& "$Tools\zipalign.exe" -c -p 4 "$stage\app.apk"
& "$Tools\aapt2.exe" dump permissions "$stage\app.apk"
Write-Output "APK $stage\app.apk"
