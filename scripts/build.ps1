param([string]$Tools)
$ErrorActionPreference='Stop'
. "$PSScriptRoot\environment.ps1"
Set-Location "$Root\app"
$o="$Root\build\run-"+[guid]::NewGuid().ToString("N")
New-Item -ItemType Directory "$o\classes" | Out-Null
function Invoke-BuildStep { $exe,$params=$args; & $exe @params; if($LASTEXITCODE){throw "$exe failed"} }
Invoke-BuildStep "$b\aapt2.exe" compile --dir res -o "$o\r.zip"
Invoke-BuildStep "$b\aapt2.exe" link -o "$o\base.apk" -I $j --manifest AndroidManifest.xml "$o\r.zip"
Invoke-BuildStep javac -encoding UTF-8 --release 8 -classpath $j -d "$o\classes" src/Main.java src/AutoDecision.java
Invoke-BuildStep jar cf "$o\app.jar" -C "$o\classes" .
Invoke-BuildStep java -cp "$b\lib\d8.jar" com.android.tools.r8.D8 --min-api 34 --lib $j --output $o "$o\app.jar"
Invoke-BuildStep jar uf "$o\base.apk" -C $o classes.dex
Invoke-BuildStep "$b\zipalign.exe" -f 4 "$o\base.apk" "$o\aligned.apk"
$key="$Root\.local\lab-debug.jks"
if(!(Test-Path $key)){Invoke-BuildStep keytool -genkeypair -keystore $key -storepass android -keypass android -alias lab -keyalg RSA -validity 3650 -dname CN=EdgeCamLab}
Invoke-BuildStep java -jar "$b\lib\apksigner.jar" sign --ks $key --ks-pass pass:android --out "$o\lab.apk" "$o\aligned.apk"
Invoke-BuildStep java -jar "$b\lib\apksigner.jar" verify "$o\lab.apk"
Copy-Item "$o\lab.apk" "$Root\build\EdgeLab.apk" -Force
