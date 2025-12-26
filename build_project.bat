@echo off
echo GaminoReward Project Build Script
echo ================================

echo Checking Java version...
java -version 2>&1

echo.
echo Looking for Java 11 installations in common locations...

set JAVA_11_FOUND=false

for /d %%d in ("C:\Program Files\Java\jdk-11*") do (
    if exist "%%d\bin\java.exe" (
        echo Found Java 11 at %%d
        set "JAVA_HOME=%%d"
        set JAVA_11_FOUND=true
        goto :found_java
    )
)

if "%JAVA_11_FOUND%"=="false" (
    for /d %%d in ("C:\Program Files\Eclipse Adoptium\jdk-11*") do (
        if exist "%%d\bin\java.exe" (
            echo Found Eclipse Adoptium Java 11 at %%d
            set "JAVA_HOME=%%d"
            set JAVA_11_FOUND=true
            goto :found_java
        )
    )
)

if "%JAVA_11_FOUND%"=="false" (
    for /d %%d in ("C:\Program Files\OpenJDK\jdk-11*") do (
        if exist "%%d\bin\java.exe" (
            echo Found OpenJDK 11 at %%d
            set "JAVA_HOME=%%d"
            set JAVA_11_FOUND=true
            goto :found_java
        )
    )
)

if "%JAVA_11_FOUND%"=="false" (
    echo.
    echo Java 11 installation not found in common locations.
    echo.
    echo Please install Java 11 from one of these sources:
    echo   - OpenJDK (https://adoptium.net/)
    echo   - Oracle JDK (https://www.oracle.com/java/technologies/downloads/#java11)
    echo.
    echo After installing Java 11, edit the gradle.properties file and uncomment
    echo the line that corresponds to your Java 11 installation path.
    echo.
    pause
    exit /b 1
)

:found_java
echo.
echo Setting JAVA_HOME to %JAVA_HOME%
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo Verifying Java version...
"%JAVA_HOME%\bin\java.exe" -version

echo.
echo Stopping any existing Gradle daemons...
call gradlew.bat --stop

echo.
echo Building the project...
call gradlew.bat build --warning-mode all

echo.
echo Build complete. Press any key to exit.
pause