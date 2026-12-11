@echo off
if not exist bin mkdir bin
if not exist dist mkdir dist
dir /s /B src\*.java > sources.txt
javac -encoding UTF-8 -d bin -cp "lib/*" @sources.txt
if %errorlevel% neq 0 (
    echo [ERREUR] Echec de la compilation !
    pause
    exit /b %errorlevel%
)
jar cfm dist\gestion-location.jar MANIFEST.MF -C bin . -C resources .
xcopy /E /I /Y lib dist\lib > nul
echo [SUCCES] Compilation et generation du JAR terminees !
pause
