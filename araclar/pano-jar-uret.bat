@echo off
REM ============================================================================
REM pano-jar-uret.bat  (araclar/pano-jar-uret.sh dosyasının Windows eşi)
REM
REM GÖREVİ : Projenin web sitesindeki canlı bekleme panosu (docs\pano.html) için
REM          docs\pano\acil-pano.jar dosyasını üretir. JAR yalnızca panonun
REM          ihtiyaç duyduğu paketleri içerir:
REM            com.acilservis.model, istisna, veri, triyaj, yonetim, pano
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
REM           İsteğe bağlı ilk argüman: derleme için kullanılacak çalışma klasörü.
REM           Bu klasör ya henüz olmamalı ya da boş olmalı; içinde dosya olan bir
REM           klasör verilirse betik hiçbir şeye dokunmadan hata verip çıkar.
REM           Verilen klasör iş bitince silinmez (derlenen sınıflar içinde kalır).
REM           Argüman verilmezse %TEMP% altında bir klasör açılır ve iş bitince,
REM           hata olsa da, silinir.
REM
REM ÇIKTI  : docs\pano\acil-pano.jar
REM          Denemek için:  java -jar docs\pano\acil-pano.jar tanitim
REM
REM NOT    : Konsolun kod sayfası Türkçe harfler için UTF-8'e (65001) alınır ve
REM          betik bitince eski haline döndürülür.
REM ============================================================================
setlocal EnableExtensions DisableDelayedExpansion

set "KOD=1"
set "SIL=0"
set "CALISMA="
set "ESKI_CP="
for /f "tokens=2 delims=:" %%c in ('chcp') do set "ESKI_CP=%%c"
if defined ESKI_CP set "ESKI_CP=%ESKI_CP: =%"
if defined ESKI_CP set "ESKI_CP=%ESKI_CP:.=%"
chcp 65001 >nul

for %%I in ("%~dp0..") do set "DEPO=%%~fI"
set "KAYNAK=%DEPO%\src\main\java"
set "KAYNAKLAR=%DEPO%\src\main\resources"
set "FONT_YOLU=com\acilservis\arayuz\fontlar"
set "CIKTI_KLASORU=%DEPO%\docs\pano"
set "CIKTI=%CIKTI_KLASORU%\acil-pano.jar"
set "ANA_SINIF=com.acilservis.pano.BeklemePanosu"

REM 0) javac ve jar komutları
set "JAVAC=javac"
set "JAR=jar"
if not defined JAVA_HOME goto komutlari_dene
if not exist "%JAVA_HOME%\bin\javac.exe" goto komutlari_dene
set "JAVAC=%JAVA_HOME%\bin\javac.exe"
set "JAR=%JAVA_HOME%\bin\jar.exe"
:komutlari_dene
"%JAVAC%" -version >nul 2>&1
if not errorlevel 1 goto javac_var
echo HATA: javac bulunamadı. JDK 17 ya da daha yenisini kurun (yalnızca JRE yetmez).
goto hata
:javac_var
"%JAR%" --version >nul 2>&1
if not errorlevel 1 goto jar_var
echo HATA: jar komutu bulunamadı. JDK 17 ya da daha yenisini kurun (yalnızca JRE yetmez).
goto hata
:jar_var

REM 1) Çalışma klasörü
if "%~1"=="" goto gecici_klasor
set "CALISMA=%~f1"
if not exist "%CALISMA%\" goto klasor_hazir
dir /b /a "%CALISMA%" 2>nul | findstr "^" >nul
if errorlevel 1 goto klasor_hazir
echo HATA: "%CALISMA%" klasörü boş değil. Olmayan ya da boş bir klasör verin;
echo       betik dolu bir klasörün içini silmez.
goto hata
:gecici_klasor
set "CALISMA=%TEMP%\acil-pano-derleme-%RANDOM%%RANDOM%"
set "SIL=1"
:klasor_hazir
set "SINIFLAR=%CALISMA%\siniflar"
mkdir "%SINIFLAR%\%FONT_YOLU%" || goto hata

REM 2) Kaynak dosyalarının listesi. Yollar src\main\java klasörüne göre ve "/" ile
REM    yazılır; böylece kullanıcı klasörünün adında Türkçe harf ya da boşluk olsa da
REM    javac'ın @dosya okuması etkilenmez. Uzun yol, for /r'nin kullandığı geçerli
REM    klasörün (%CD%) başından atılarak kısaltılır.
pushd "%KAYNAK%" || goto hata
set "ONEK=%CD%\"
set "LISTE=%CALISMA%\kaynaklar.txt"
type nul > "%LISTE%"
set /a SAYI=0
set "EKSIK="
for %%P in (model istisna veri triyaj yonetim pano) do call :paket_ekle %%P
if defined EKSIK goto liste_hatasi
echo Derlenecek kaynak dosyası: %SAYI%

REM 3) Derleme (Java 17 için)
"%JAVAC%" --release 17 -encoding UTF-8 -nowarn -d "%SINIFLAR%" @"%LISTE%"
if errorlevel 1 goto derleme_hatasi
popd

REM 4) Yazı tipleri ve lisans metinleri
for %%D in (Hind-Regular.ttf Hind-Bold.ttf OverpassMono-Regular.ttf Hind-OFL.txt OverpassMono-OFL.txt) do copy /y "%KAYNAKLAR%\%FONT_YOLU%\%%D" "%SINIFLAR%\%FONT_YOLU%\" >nul || goto hata

REM 5) JAR (ana sınıf: bekleme panosu)
if not exist "%CIKTI_KLASORU%\" mkdir "%CIKTI_KLASORU%" || goto hata
if exist "%CIKTI%" del /q "%CIKTI%"
"%JAR%" --create --file "%CIKTI%" --main-class %ANA_SINIF% -C "%SINIFLAR%" .
if errorlevel 1 goto jar_hatasi

for %%A in ("%CIKTI%") do echo Tamam: %CIKTI% (%%~zA bayt)
echo Masaüstünde denemek için: java -jar "%CIKTI%" tanitim
set "KOD=0"
goto bitir

:liste_hatasi
popd
goto hata

:derleme_hatasi
popd
echo HATA: derleme başarısız.
goto hata

:jar_hatasi
echo HATA: JAR oluşturulamadı.
goto hata

:hata
set "KOD=1"

:bitir
if "%SIL%"=="1" if exist "%CALISMA%\" rmdir /s /q "%CALISMA%"
if defined ESKI_CP chcp %ESKI_CP% >nul
endlocal & exit /b %KOD%

REM ---------------------------------------------------------------------------
REM Alt yordamlar (call ile çağrılır)

:paket_ekle
if exist "com\acilservis\%~1\" goto paket_var
echo HATA: paket klasörü yok: %KAYNAK%\com\acilservis\%~1
set "EKSIK=1"
exit /b 1
:paket_var
for /r "com\acilservis\%~1" %%F in (*.java) do call :dosya_ekle "%%F"
exit /b 0

:dosya_ekle
set "DOSYA=%~1"
call set "DOSYA=%%DOSYA:%ONEK%=%%"
set "DOSYA=%DOSYA:\=/%"
>>"%LISTE%" echo "%DOSYA%"
set /a SAYI+=1
exit /b 0
