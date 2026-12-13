$Root=(Resolve-Path "$PSScriptRoot\..").Path
$cfg="$Root\.local\tools.path"
if(!$Tools -and (Test-Path $cfg)){$Tools=Get-Content $cfg -First 1}
if($Tools){
    $Tools=(Resolve-Path $Tools).Path
    $env:JAVA_HOME=(Get-ChildItem $Tools -Directory -Filter "jdk17*" | Select-Object -First 1).FullName
    $b="$Tools\android-15"
    $j="$Tools\android-35\android.jar"
}else{
    $b="$env:ANDROID_HOME\build-tools\35.0.0"
    $j="$env:ANDROID_HOME\platforms\android-35\android.jar"
}
if($env:JAVA_HOME){$env:Path="$env:JAVA_HOME\bin;$env:Path"}
if(!(Get-Command javac -ErrorAction SilentlyContinue)){throw 'Set JAVA_HOME to a JDK 17 installation.'}
New-Item -ItemType Directory -Force "$Root\.local","$Root\build" | Out-Null
