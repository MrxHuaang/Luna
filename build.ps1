$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$sdk="$env:LOCALAPPDATA\Android\Sdk"
if($env:ANDROID_HOME){$sdk=$env:ANDROID_HOME}
$bt="$sdk\build-tools\36.0.0"
$jar="$sdk\platforms\android-35\android.jar"
function Check-Result { if($LASTEXITCODE -ne 0){throw "Build failed $LASTEXITCODE"} }
New-Item -ItemType Directory -Force build/classes,build/gen,build/dex | Out-Null
& "$bt\aapt2.exe" compile --dir res -o build/res.zip
Check-Result
& "$bt\aapt2.exe" link -I $jar --manifest AndroidManifest.xml --java build/gen -o build/base.apk build/res.zip -0 wav
Check-Result
$src=(Get-ChildItem src,build/gen -Recurse -Filter *.java).FullName
javac --release 11 -encoding UTF-8 -classpath $jar -d build/classes $src
Check-Result
jar cf build/code.jar -C build/classes .
Check-Result
& "$bt\d8.bat" --lib $jar --min-api 31 --output build/dex build/code.jar
Check-Result
jar uf build/base.apk -C build/dex classes.dex
Check-Result
& "$bt\zipalign.exe" -f 4 build/base.apk build/align.apk
Check-Result
if(!$env:LUNA_SIGN_PASS){$env:LUNA_SIGN_PASS=Read-Host "Clave local de firma" -MaskInput}
if(!(Test-Path ../luna.jks)){ keytool -genkeypair -alias luna -keyalg RSA -keysize 3072 -validity 10000 -keystore ../luna.jks -storepass:env LUNA_SIGN_PASS -keypass:env LUNA_SIGN_PASS -dname "CN=Luna Personal" ; Check-Result }
& "$bt\apksigner.bat" sign --ks ../luna.jks --ks-pass env:LUNA_SIGN_PASS --out build/Luna.apk build/align.apk
Check-Result
& "$bt\apksigner.bat" verify --verbose build/Luna.apk
Check-Result

