@echo off
REM ===============================================================
REM  Membungkus Cakrana menjadi folder aplikasi berisi Cakrana.exe
REM  Langkah sebelumnya: di IntelliJ, Maven > Lifecycle > clean lalu package
REM ===============================================================
set JAR=cakrana-1.0-SNAPSHOT.jar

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

REM --win-console menampilkan jendela hitam berisi pesan error saat dicoba.
REM Hapus opsi itu bila aplikasi sudah berjalan baik.
jpackage --type app-image --name Cakrana --input target\input --main-jar %JAR% --main-class com.cakrana.Launcher --dest target\exe --win-console

if errorlevel 1 (
    echo.
    echo jpackage gagal. Salin pesan error di atas dan kirim ke Claude.
    goto selesai
)
echo.
echo Berhasil. Buka: target\exe\Cakrana\Cakrana.exe

:selesai
pause
