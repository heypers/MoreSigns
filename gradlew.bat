@echo off
setlocal
set "APP_HOME=%~dp0"
powershell.exe -NoProfile -File "%APP_HOME%gradle\bootstrap-wrapper.ps1"
if errorlevel 1 exit /b 1
set "JAVA_EXE=java.exe"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
"%JAVA_EXE%" %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=gradlew" -jar "%APP_HOME%gradle\wrapper\gradle-wrapper.jar" %*
exit /b %errorlevel%
