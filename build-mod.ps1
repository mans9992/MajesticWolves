$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"
$GradleVersion = "8.8"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$Tools = Join-Path $Root ".tools"
$GradleHome = Join-Path $Tools "gradle-$GradleVersion"
$Zip = Join-Path $Tools "gradle-$GradleVersion-bin.zip"
$GradleExe = Join-Path $GradleHome "bin\gradle.bat"
$Log = Join-Path $Root "build-log.txt"
try {
  Start-Transcript -Path $Log -Append | Out-Null
  Write-Host "Папка проекта: $Root"
  $Javac = Get-Command javac.exe -ErrorAction SilentlyContinue
  if (-not $Javac) { $Javac = Get-Command javac -ErrorAction SilentlyContinue }
  if (-not $Javac) { throw "Не найден javac. Нужен установленный JDK 17 и настроенный PATH." }
  $VersionText = (& $Javac.Source -version 2>&1 | Out-String).Trim()
  Write-Host "Компилятор: $VersionText"
  if ($VersionText -notmatch '\b17\.') { throw "Требуется JDK 17. Обнаружено: $VersionText" }
  New-Item -ItemType Directory -Force -Path $Tools | Out-Null
  if (-not (Test-Path $GradleExe)) {
    Write-Host "Загружаю Gradle $GradleVersion. Это может занять несколько минут..."
    Invoke-WebRequest -Uri "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip" -OutFile $Zip -UseBasicParsing
    Expand-Archive -Path $Zip -DestinationPath $Tools -Force
    Remove-Item $Zip -Force
  }
  if (-not (Test-Path $GradleExe)) { throw "После распаковки не найден gradle.bat: $GradleExe" }
  Push-Location $Root
  try {
    & $GradleExe --no-daemon clean build
    $GradleExit = $LASTEXITCODE
  } finally { Pop-Location }
  if ($GradleExit -ne 0) { throw "Gradle завершился с кодом $GradleExit. См. полный журнал выше." }
  $Jar = Get-ChildItem (Join-Path $Root "build\libs") -Filter "*.jar" -File | Where-Object { $_.Name -notmatch 'sources|javadoc' } | Select-Object -First 1
  if (-not $Jar) { throw "Сборка завершилась, но JAR не найден в build\libs." }
  Write-Host "СБОРКА УСПЕШНА: $($Jar.FullName)" -ForegroundColor Green
} catch {
  Write-Host "ОШИБКА: $($_.Exception.Message)" -ForegroundColor Red
  Write-Host "Полный журнал: $Log"
  exit 1
} finally {
  try { Stop-Transcript | Out-Null } catch {}
}
