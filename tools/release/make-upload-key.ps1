# 이르나 업로드 키 만들기 (TSK-442). 사용자가 직접 실행해요.
# 비밀번호는 실행 중에 직접 쳐요. 이 파일과 저장소에는 비밀번호가 남지 않아요.
# 결과: C:\Users\<사용자>\.irna-signing\irna-upload.jks, keystore.properties
#       같은 폴더를 E:\claude-backup\irna-signing\ 에 백업 복사

$ErrorActionPreference = 'Stop'
$dir = Join-Path $env:USERPROFILE '.irna-signing'
$jks = Join-Path $dir 'irna-upload.jks'
if (Test-Path $jks) { Write-Host "이미 키가 있어요: $jks. 새로 만들지 않아요."; exit 1 }

$keytool = Get-Command keytool -ErrorAction SilentlyContinue
if (-not $keytool) {
    $cands = @("$env:ProgramFiles\Android\Android Studio\jbr\bin\keytool.exe", "$env:JAVA_HOME\bin\keytool.exe")
    $keytool = $cands | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
} else { $keytool = $keytool.Source }
if (-not $keytool) { Write-Host 'keytool을 찾지 못했어요.'; exit 1 }

$p1 = Read-Host '키 비밀번호(8자 이상)를 쳐 주세요' -AsSecureString
$p2 = Read-Host '한 번 더 쳐 주세요' -AsSecureString
$plain1 = [Runtime.InteropServices.Marshal]::PtrToStringBSTR([Runtime.InteropServices.Marshal]::SecureStringToBSTR($p1))
$plain2 = [Runtime.InteropServices.Marshal]::PtrToStringBSTR([Runtime.InteropServices.Marshal]::SecureStringToBSTR($p2))
if ($plain1 -ne $plain2 -or $plain1.Length -lt 8) { Write-Host '두 번 친 값이 다르거나 8자보다 짧아요.'; exit 1 }

New-Item -ItemType Directory -Force $dir | Out-Null
& $keytool -genkeypair -v -keystore $jks -storetype PKCS12 -alias upload -keyalg RSA -keysize 4096 -validity 10000 `
    -dname 'CN=Lumian, O=Lumian, C=KR' -storepass $plain1 -keypass $plain1 | Out-Null
if ($LASTEXITCODE -ne 0) { Write-Host '키 만들기에 실패했어요.'; exit 1 }

$props = @"
storeFile=$($jks -replace '\\','/')
storePassword=$plain1
keyAlias=upload
keyPassword=$plain1
"@
Set-Content -Path (Join-Path $dir 'keystore.properties') -Value $props -Encoding ascii
$plain1 = $null; $plain2 = $null

$backup = 'E:\claude-backup\irna-signing'
New-Item -ItemType Directory -Force $backup | Out-Null
Copy-Item -Path (Join-Path $dir '*') -Destination $backup -Force
Write-Host "만들었어요: $jks"
Write-Host "백업했어요: $backup"
Write-Host '비밀번호는 따로 안전한 곳(비밀번호 관리자 등)에도 적어 두세요.'
