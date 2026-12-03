@echo off
setlocal
cd /d "%~dp0"

echo ============================================
echo  InventaPlus - Ejecutando pruebas JUnit 5
echo ============================================

call build.bat
if errorlevel 1 exit /b 1

powershell -NoProfile -ExecutionPolicy Bypass -Command "$archivos = Get-ChildItem -Recurse -Filter *.java 'src\test\java' | ForEach-Object { $_.FullName }; & javac --release 11 -encoding UTF-8 -cp 'out;lib/*;lib/test/*' -d out $archivos; exit $LASTEXITCODE"
if errorlevel 1 goto error

java -cp "out;lib/*;lib/test/*" org.junit.platform.console.ConsoleLauncher execute --scan-class-path out --disable-banner --details=summary
if errorlevel 1 goto error

echo.
echo Todas las pruebas terminaron correctamente.
goto fin

:error
echo.
echo Algunas pruebas fallaron. Revise el detalle de arriba.
pause
exit /b 1

:fin
endlocal
