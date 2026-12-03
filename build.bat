@echo off
setlocal
cd /d "%~dp0"

echo ============================================
echo  InventaPlus - Compilando el proyecto
echo ============================================

if not exist out mkdir out

powershell -NoProfile -ExecutionPolicy Bypass -Command "$archivos = Get-ChildItem -Recurse -Filter *.java 'src\main\java' | ForEach-Object { $_.FullName }; & javac --release 11 -encoding UTF-8 -cp 'lib/*' -d out $archivos; exit $LASTEXITCODE"
if errorlevel 1 goto error

if exist "src\main\resources" (
    xcopy /e /i /y "src\main\resources\*" "out\" >nul
)

echo.
echo Compilacion terminada. Los archivos quedaron en la carpeta out.
goto fin

:error
echo.
echo ERROR: no se pudo compilar. Revise los mensajes de arriba.
pause
exit /b 1

:fin
endlocal
