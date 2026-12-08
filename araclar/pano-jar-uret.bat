@echo off
REM ============================================================================
REM pano-jar-uret.bat  (araclar/pano-jar-uret.sh dosyasının Windows eşi)
REM
REM GÖREVİ : Projenin web sitesindeki canlı bekleme panosu (docs\pano.html) için
REM          docs\pano\acil-pano.jar dosyasını üretir. JAR yalnızca panonun
REM          ihtiyaç duyduğu paketleri içerir:
REM            com.acilservis.model, istisna, veri, yonetim, pano
REM          ve panonun kullandığı yazı tiplerini (Hind, Overpass Mono) lisans
REM          metinleriyle birlikte. JavaFX, konsol menüsü ve öbür paketler girmez;
REM          JAR'ın ana sınıfı com.acilservis.pano.BeklemePanosu'dur.
REM
REM NEDEN  : Tarayıcıda Java'yı çalıştıran CheerpJ, Swing'i çalıştırır ama JavaFX'i
REM          çalıştıramaz. Sınıflar Java 17 için derlenir (--release 17); sayfa
REM          CheerpJ'yi "version: 17" ile başlatır.
REM
REM GEREKEN: JDK 17 ya da daha yeni (javac ve jar). JAVA_HOME tanımlıysa onun bin
REM          klasöründeki javac ve jar kullanılır, değilse PATH'teki. Maven gerekmez.
REM
REM KULLANIM: Depo klasöründe komut satırına
REM             araclar\pano-jar-uret.bat
REM           İsteğe bağlı ilk argüman: derleme için kullanılacak geçici klasör.
REM           Verilmezse %TEMP% altında bir klasör açılır ve iş bitince silinir.
REM
REM ÇIKTI  : docs\pano\acil-pano.jar
REM          Denemek için:  java -jar docs\pano\acil-pano.jar tanitim
REM ============================================================================
chcp 65001 >nul
setlocal EnableExtensions EnableDelayedExpansion

for %%I in ("%~dp0..") do set "DEPO=%%~fI"
set "KAYNAK=%DEPO%\src\main\java"
set "KAYNAKLAR=%DEPO%\src\main\resources"
set "FONT_YOLU=com\acilservis\arayuz\fontlar"
set "CIKTI_KLASORU=%DEPO%\docs\pano"
set "CIKTI=%CIKTI_KLASORU%\acil-pano.jar"
set "ANA_SINIF=com.acilservis.pano.BeklemePanosu"

set "JAVAC=javac"
set "JAR=jar"
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" (
        set "JAVAC=%JAVA_HOME%\bin\javac.exe"
        set "JAR=%JAVA_HOME%\bin\jar.exe"
    )
)
"%JAVAC%" -version >nul 2>&1
if errorlevel 1 (
    echo HATA: javac bulunamadı. JDK 17 ya da daha yenisini kurun ^(yalnızca JRE yetmez^).
    exit /b 1
)

if "%~1"=="" (
    set "CALISMA=%TEMP%\acil-pano-derleme-%RANDOM%%RANDOM%"
    set "SIL=1"
) else (
    set "CALISMA=%~f1"
    set "SIL=0"
)
if exist "%CALISMA%" rmdir /s /q "%CALISMA%"
set "SINIFLAR=%CALISMA%\siniflar"
mkdir "%SINIFLAR%\%FONT_YOLU%" || exit /b 1

REM 1) Kaynak dosyalarının listesi. Yollar src\main\java klasörüne göre ve "/" ile
REM    yazılır; böylece kullanıcı klasörünün adında Türkçe harf ya da boşluk olsa da
REM    javac'ın @dosya okuması etkilenmez.
pushd "%KAYNAK%" || exit /b 1
set "LISTE=%CALISMA%\kaynaklar.txt"
type nul > "%LISTE%"
set /a SAYI=0
for %%P in (model istisna veri yonetim pano) do (
    if not exist "com\acilservis\%%P" (
        echo HATA: paket klasörü yok: %KAYNAK%\com\acilservis\%%P
        popd
        exit /b 1
    )
    for /r "com\acilservis\%%P" %%F in (*.java) do (
        set "DOSYA=%%F"
        set "DOSYA=!DOSYA:%KAYNAK%\=!"
        set "DOSYA=!DOSYA:\=/!"
        echo !DOSYA!>> "%LISTE%"
        set /a SAYI+=1
    )
)
echo Derlenecek kaynak dosyası: !SAYI!

REM 2) Derleme (Java 17 için)
"%JAVAC%" --release 17 -encoding UTF-8 -nowarn -d "%SINIFLAR%" @"%LISTE%"
if errorlevel 1 (
    popd
    echo HATA: derleme başarısız.
    exit /b 1
)
popd

REM 3) Yazı tipleri ve lisans metinleri
for %%D in (Hind-Regular.ttf Hind-Bold.ttf OverpassMono-Regular.ttf Hind-OFL.txt OverpassMono-OFL.txt) do (
    copy /y "%KAYNAKLAR%\%FONT_YOLU%\%%D" "%SINIFLAR%\%FONT_YOLU%\" >nul || exit /b 1
)

REM 4) JAR (ana sınıf: bekleme panosu)
if not exist "%CIKTI_KLASORU%" mkdir "%CIKTI_KLASORU%"
if exist "%CIKTI%" del /q "%CIKTI%"
"%JAR%" --create --file "%CIKTI%" --main-class %ANA_SINIF% -C "%SINIFLAR%" .
if errorlevel 1 (
    echo HATA: JAR oluşturulamadı.
    exit /b 1
)

if "%SIL%"=="1" rmdir /s /q "%CALISMA%"
for %%A in ("%CIKTI%") do echo Tamam: %CIKTI% (%%~zA bayt)
echo Masaüstünde denemek için: java -jar "%CIKTI%" tanitim
endlocal
