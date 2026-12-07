@echo off
REM ===============================================================
REM  Membungkus Cakrana menjadi folder aplikasi berisi Cakrana.exe
REM ===============================================================
set JAR=cakrana-1.0-SNAPSHOT.jar

where mvn >nul 2>nul
if %errorlevel%==0 (
    echo Mengompilasi ulang proyek dengan Maven...
    call mvn clean package -DskipTests
    if errorlevel 1 (
        echo.
        echo Maven package gagal. Periksa pesan error di atas.
        goto selesai
    )
) else (
    echo [Info] Perintah mvn tidak ada di PATH Windows.
    echo Pastikan sudah menjalankan Maven ^> Lifecycle ^> clean lalu package di IntelliJ.
)

if not exist target\%JAR% (
    echo File target\%JAR% belum ada. Jalankan Maven package dulu.
    goto selesai
)
if not exist target\libs (
    echo Folder target\libs belum ada. Jalankan Maven package dulu.
    goto selesai
)

if exist target\input rmdir /s /q target\input
if exist target\exe rmdir /s /q target\exe
mkdir target\input
mkdir target\exe
copy target\libs\*.jar target\input\ >nul
copy target\%JAR% target\input\ >nul

jpackage --type app-image --name Cakrana --input target\input --main-jar %JAR% --main-class com.cakrana.view.Launcher --dest target\exe

if errorlevel 1 (
    echo.
    echo jpackage gagal. Periksa pesan error di atas.
    goto selesai
)
echo.
echo Berhasil. Buka: target\exe\Cakrana\Cakrana.exe

:selesai
pause