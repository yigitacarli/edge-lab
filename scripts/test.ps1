param([string]$Tools)
$ErrorActionPreference='Stop'
. "$PSScriptRoot\environment.ps1"
$out="$Root\build\tests"
New-Item -ItemType Directory -Force $out | Out-Null
javac -encoding UTF-8 --release 8 -d $out "$Root\app\src\AutoDecision.java" "$Root\tests\AutoDecisionTest.java"
if($LASTEXITCODE){throw 'Test compilation failed'}
java -cp $out com.edgecam.lab.AutoDecisionTest
if($LASTEXITCODE){throw 'Decision tests failed'}
