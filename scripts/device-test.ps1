param([string]$Adb)
$ErrorActionPreference="Stop"
if(!$Adb){
  $config="$PSScriptRoot\..\.local\tools.path"
  if(Test-Path $config){$Adb=Join-Path (Get-Content $config -First 1) 'platform-tools\adb.exe'}
  elseif($env:ANDROID_HOME){$Adb="$env:ANDROID_HOME\platform-tools\adb.exe"}
  else{$Adb='adb'}
}
function Assert-LabForeground {
 if(!(& $Adb shell dumpsys window | Select-String "mCurrentFocus=.*com.edgecam.lab/")) {throw "EdgeCam Lab is not foreground"}
}
function Read-CameraSample {
 $dump=(& $Adb shell "dumpsys media.camera | grep -A1 -E 'Dims:|Frames produced|android.control.(afState|afMode|aeState|aeExposureCompensation) ' " ) -join "`n"
 if($dump -notmatch "Dims: 1440 x 1080" -or $dump -notmatch "Dims: 4000 x 3000"){throw "Unexpected stream geometry"}
 if($dump -notmatch '(?s)Dims: 1440 x 1080.*?Frames produced: (\d+), last timestamp: (\d+)'){throw "Missing frames"}
 $sample=@{N=[long]$Matches[1]; T=[long]$Matches[2]}
 foreach($key in 'afState','afMode','aeState','aeExposureCompensation'){
 if($dump -match ("android.control."+$key+" .*?\n\s*\[([^\]]+)\]")){$sample[$key]=$Matches[1].Trim()}
 }
 [pscustomobject]$sample
}
& $Adb shell am start -W -n com.edgecam.lab/.Main | Out-Null
Start-Sleep -Seconds 2
Assert-LabForeground
if(!(& $Adb shell wm size | Select-String '1440x3120')){throw 'Requires S25 Edge QHD+'}
$first=Read-CameraSample
Assert-LabForeground
& $Adb shell "input tap 1030 2470; input tap 680 1280; sleep 1"
$tap=Read-CameraSample
Assert-LabForeground
& $Adb shell input tap 720 2470
Start-Sleep -Seconds 4
$last=Read-CameraSample
$first,$tap,$last | Format-Table N,afMode,afState,aeState,aeExposureCompensation
if($last.T -le $first.T -or $tap.aeExposureCompensation -le 0 -or $tap.afMode -ne 'AUTO' -or $last.afMode -ne 'CONTINUOUS_PICTURE' -or $last.aeExposureCompensation -ne '0'){throw 'Focus, stream or EV check failed'}
"Preview frames per second: "+[Math]::Round(1e9*($last.N-$first.N)/($last.T-$first.T),2)
Assert-LabForeground
& $Adb shell "input swipe 720 1300 720 1300 810; sleep 1"
$lock=Read-CameraSample
Assert-LabForeground
& $Adb shell "input tap 720 1300; sleep 1; input swipe 650 1450 650 1210 330; sleep 1"
$drag=Read-CameraSample
Assert-LabForeground
& $Adb shell input tap 720 2470
$lock,$drag | Format-Table afMode,afState,aeState,aeExposureCompensation
if($lock.aeState -ne 'LOCKED' -or $lock.afState -ne 'FOCUSED_LOCKED'){throw 'Hold lock failed or scene lacks contrast'}
if($drag.aeState -eq 'LOCKED' -or $drag.aeExposureCompensation -le 0){throw 'Unlock or drag failed'}
