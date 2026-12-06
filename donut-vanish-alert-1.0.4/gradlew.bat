@echo off
setlocal EnableExtensions
set "VERSION=9.5.1"
set "ROOT=%USERPROFILE%\.gradle\wrapper\manual"
set "BASE=%ROOT%\gradle-%VERSION%"
set "EXE=%BASE%\bin\gradle.bat"
if not exist "%EXE%" (
  set "ZIP=%TEMP%\gradle-%VERSION%-bin.zip"
  echo Downloading Gradle %VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; New-Item -ItemType Directory -Force -Path '%ROOT%' | Out-Null; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip' -OutFile '%TEMP%\gradle-%VERSION%-bin.zip'; Expand-Archive -Force '%TEMP%\gradle-%VERSION%-bin.zip' '%ROOT%'"
  if errorlevel 1 exit /b 1
)
call "%EXE%" %*
exit /b %ERRORLEVEL%
