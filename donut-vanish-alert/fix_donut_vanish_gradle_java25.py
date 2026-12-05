#!/usr/bin/env python3
"""
Donut Vanish Alert - Gradle wrapper repair script.

Run this from inside the donut-vanish-alert project folder:
    python fix_donut_vanish_gradle_java25.py

This repairs the Windows Gradle wrapper and configures Gradle 9.1.0
for Java 25. It does not modify your mod source files.
"""
import os
import sys
import urllib.request
from pathlib import Path

GRADLE_VERSION = "9.1.0"
WRAPPER_JAR_URLS = [
    f"https://raw.githubusercontent.com/gradle/gradle/v{GRADLE_VERSION}/gradle/wrapper/gradle-wrapper.jar",
    f"https://github.com/gradle/gradle/raw/refs/tags/v{GRADLE_VERSION}/gradle/wrapper/gradle-wrapper.jar",
]

GRADLEW_BAT = r"""@echo off
setlocal
set DIRNAME=%~dp0
set APP_HOME=%DIRNAME%
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi
set APP_BASE_NAME=%~n0

if defined JAVA_HOME (
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA_EXE=java.exe"
)

"%JAVA_EXE%" -version >NUL 2>&1
if errorlevel 1 (
    echo ERROR: Java was not found. Check JAVA_HOME or your PATH.
    exit /b 1
)

set "CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar"
"%JAVA_EXE%" "-Xmx64m" "-Xms64m" %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
set EXIT_CODE=%ERRORLEVEL%
endlocal & exit /b %EXIT_CODE%
"""

def find_project_root():
    here = Path.cwd()
    candidates = [here, here / "donut-vanish-alert"]
    for candidate in candidates:
        if (candidate / "build.gradle").is_file() or (candidate / "build.gradle.kts").is_file():
            return candidate.resolve()
    return None

def main():
    root = find_project_root()
    if root is None:
        print("ERROR: Could not find build.gradle or build.gradle.kts.")
        print("Run this script from inside donut-vanish-alert,")
        print("or from the folder that contains donut-vanish-alert.")
        sys.exit(1)

    wrapper_dir = root / "gradle" / "wrapper"
    wrapper_dir.mkdir(parents=True, exist_ok=True)

    bat_path = root / "gradlew.bat"
    jar_path = wrapper_dir / "gradle-wrapper.jar"
    props_path = wrapper_dir / "gradle-wrapper.properties"

    print(f"Project folder: {root}")

    # Write a Windows wrapper launcher.
    bat_path.write_text(GRADLEW_BAT, encoding="utf-8", newline="\r\n")
    print(f"Created: {bat_path}")

    # Download the matching official wrapper JAR to a temporary file first.
    downloaded = False
    for url in WRAPPER_JAR_URLS:
        temp_path = wrapper_dir / "gradle-wrapper.jar.download"
        try:
            print(f"Downloading Gradle {GRADLE_VERSION} wrapper...")
            request = urllib.request.Request(
                url, headers={"User-Agent": "DonutVanishAlert-Gradle-Fixer"}
            )
            with urllib.request.urlopen(request, timeout=30) as response:
                data = response.read()
            if len(data) < 10000 or not data.startswith(b"PK"):
                raise RuntimeError("Downloaded file does not look like a valid JAR.")
            temp_path.write_bytes(data)
            os.replace(temp_path, jar_path)
            print(f"Downloaded wrapper JAR ({len(data):,} bytes).")
            downloaded = True
            break
        except Exception as exc:
            print(f"Download failed: {exc}")
            try:
                temp_path.unlink(missing_ok=True)
            except OSError:
                pass

    if not downloaded:
        print("ERROR: Could not download the Gradle wrapper JAR.")
        print("Check your internet connection and run this script again.")
        sys.exit(1)

    # Use real newline characters; overwrite old Gradle 8.14.3 settings.
    properties = (
        "distributionBase=GRADLE_USER_HOME\n"
        "distributionPath=wrapper/dists\n"
        f"distributionUrl=https\\://services.gradle.org/distributions/gradle-{GRADLE_VERSION}-bin.zip\n"
        "networkTimeout=30000\n"
        "validateDistributionUrl=true\n"
        "zipStoreBase=GRADLE_USER_HOME\n"
        "zipStorePath=wrapper/dists\n"
    )
    props_path.write_text(properties, encoding="utf-8", newline="\n")
    print(f"Configured Gradle {GRADLE_VERSION}: {props_path}")

    print("\nRepair complete. Now run:")
    print("  gradlew.bat --version")
    print("  gradlew.bat build")
    print("\nIf the build reports a new error, send the complete new error output.")

if __name__ == "__main__":
    main()
