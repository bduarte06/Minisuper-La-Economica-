@echo off
setlocal
cd /d "%~dp0"

if not exist "out\hn\uth\poo\inventaplus\app\Main.class" (
    call build.bat
    if errorlevel 1 exit /b 1
)

echo ============================================
echo  InventaPlus - Minisuper La Economica
echo ============================================
echo.
java -cp "out;lib/*" hn.uth.poo.inventaplus.app.Main
if errorlevel 1 (
    echo.
    echo El programa termino con un error. Revise el mensaje de arriba.
    pause
)
endlocal
