@echo off
setlocal

where mvn.cmd >nul 2>nul
if not errorlevel 1 (
    call mvn.cmd %*
    exit /b %ERRORLEVEL%
)

for /d %%V in ("%USERPROFILE%\.m2\wrapper\dists\apache-maven-*") do (
    for /d %%D in ("%%~fV\*") do (
        if exist "%%~fD\bin\mvn.cmd" (
            call "%%~fD\bin\mvn.cmd" %*
            exit /b %ERRORLEVEL%
        )
    )
)

echo Maven was not found. Install Maven 3.9.9 or newer, then run this command again.
exit /b 1
