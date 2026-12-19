@echo off
setlocal
if not defined JAVA_HOME if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" (
    set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
)
pushd "%~dp0..\android" || goto no_project
call gradlew.bat :sky-banner-lab:run
set "BUILD_EXIT_CODE=%ERRORLEVEL%"
popd
if "%BUILD_EXIT_CODE%"=="0" exit /b 0
echo.
echo Sky Banner Lab could not start. See the error above.
pause
exit /b %BUILD_EXIT_CODE%

:no_project
echo The Android project folder could not be opened.
pause
exit /b 1
