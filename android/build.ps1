# Builds TeamSwimMeetCoachTimer.apk without Gradle. Run from this folder:  powershell -ExecutionPolicy Bypass -File build.ps1
# Needs: a JDK (17+), Android SDK "platforms;android-34" and "build-tools;34.0.0".
# Set SWIM_SDK to your SDK folder (default C:\swimsdk) and JAVA_HOME if java is not already on PATH.
$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$sdk = if ($env:SWIM_SDK) { $env:SWIM_SDK } else { "C:\swimsdk" }
if (-not $env:JAVA_HOME -and (Test-Path "$sdk\jdk")) { $env:JAVA_HOME = "$sdk\jdk" }
if ($env:JAVA_HOME) { $env:Path = "$env:JAVA_HOME\bin;" + $env:Path }
$bt = "$sdk\build-tools\34.0.0"; $jar = "$sdk\platforms\android-34\android.jar"
$out = "$root\build"; Remove-Item $out -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory "$out\classes","$out\dex","$root\assets" -Force | Out-Null
Copy-Item "$root\..\web\index.html" "$root\assets\index.html" -Force
& javac --release 8 -cp $jar -d "$out\classes" "$root\src\com\swimtimer\MainActivity.java" "$root\src\com\swimtimer\Ble.java"
$cls = Get-ChildItem "$out\classes" -Recurse -Filter *.class | ForEach-Object FullName
& "$bt\d8.bat" --lib $jar --min-api 29 --output "$out\dex" @cls
& "$bt\aapt2.exe" link -o "$out\base.apk" -I $jar --manifest "$root\AndroidManifest.xml" -A "$root\assets" --min-sdk-version 29 --target-sdk-version 34 --version-code 2 --version-name 0.1.0
Push-Location "$out\dex"; & jar uf "$out\base.apk" classes.dex; Pop-Location
& "$bt\zipalign.exe" -f -p 4 "$out\base.apk" "$out\aligned.apk"
# Your own signing key: made on first build and kept next to this script (never commit it; it is git-ignored).
# To update an app you already installed, copy that install's keystore here as swim.keystore first.
$ks = "$root\swim.keystore"
if (-not (Test-Path $ks)) { & keytool -genkeypair -keystore $ks -storepass android -keypass android -alias swim -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=SwimTimer" }
& "$bt\apksigner.bat" sign --ks $ks --ks-pass pass:android --key-pass pass:android --out "$root\TeamSwimMeetCoachTimer.apk" "$out\aligned.apk"
Write-Host "Built $root\TeamSwimMeetCoachTimer.apk"
