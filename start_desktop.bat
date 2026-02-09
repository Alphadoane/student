@echo off
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
echo Starting Desktop App (Gradle)...
.\gradlew.bat desktopApp:run
pause
