param([string]$Source = "$PSScriptRoot\..\..\src\cn\local\quickskip")
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$jdk = $env:JAVA_HOME
if (!$jdk) { throw 'Set JAVA_HOME to JDK 17 or 21.' }
$out = Join-Path $PSScriptRoot "..\..\build\$([guid]::NewGuid().ToString('N'))"
New-Item -ItemType Directory -Path $out | Out-Null
$stubs = (Get-ChildItem -LiteralPath "$PSScriptRoot\src" -Filter '*.java' -File -Recurse).FullName
$production = (Get-ChildItem -LiteralPath $Source -Filter '*.java' -File | Where-Object {
    $_.Name -notin 'Targets.java','Page.java' -and $_.Name -notlike '*Activity.java'
}).FullName
Write-Output "Host JVM simulation only. Android device and UI behavior are not tested."
& "$jdk\bin\javac.exe" -encoding UTF-8 --release 8 -Xlint:-options -d $out $stubs $production
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
foreach ($sdk in @(26,33,34,36,37)) {
    Write-Output "Simulated SDK_INT=$sdk"
    & "$jdk\bin\java.exe" "-Dsim.sdk=$sdk" -cp $out cn.local.quickskip.Harness
    if ($LASTEXITCODE -ne 0) { throw "Simulation failed for $sdk" }
}
