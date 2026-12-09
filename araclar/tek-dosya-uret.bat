@echo off
REM ============================================================================
REM tek-dosya-uret.bat  (araclar/tek-dosya-uret.sh dosyasının Windows eşi)
REM
REM GÖREVİ : Projenin tek dosyalık, çift tıklamayla açılan sürümünü üretir ve web
REM          sitesinin indirme bağlantısının gösterdiği yere kopyalar:
REM            1) Maven'ı "tekdosya" profiliyle çalıştırır (pom.xml):
REM                 target\acil-servis-0.1.0-tek.jar
REM            2) bu dosyayı docs\indir\acil-servis.jar adıyla kopyalar.
REM          JAR, JavaFX'in Windows, Linux ve macOS (Apple Silicon) kitaplıklarını
REM          içinde taşır; ana sınıfı com.acilservis.Baslatici'dir. Aynı dosya JavaFX
REM          uygulamasını, "sunum", "konsol" ve "pano" argümanlarıyla öbür kipleri açar.
REM
REM NEDEN  : Sitedeki indirme düğmesi her zaman docs\indir\acil-servis.jar dosyasını
REM          gösterir; sürüm numarası dosya adında olmasın diye kopya kısa adla yazılır.
REM
REM GEREKEN: JDK 17 ya da daha yeni. Maven kurulu olması gerekmez; deponun kendi
REM          Maven sarmalayıcısı (mvnw.cmd) kullanılır. İlk çalıştırmada internet
REM          gerekir (Maven ve JavaFX kitaplıkları indirilir).
REM
REM KULLANIM: Depo klasöründe komut satırına
REM             araclar\tek-dosya-uret.bat
REM
REM ÇIKTI  : target\acil-servis-0.1.0-tek.jar ve docs\indir\acil-servis.jar
REM          Denemek için:  java -jar docs\indir\acil-servis.jar sunum
REM
REM NOT    : Konsolun kod sayfası Türkçe harfler için UTF-8'e (65001) alınır ve
REM          betik bitince eski haline döndürülür.
REM ============================================================================
setlocal EnableExtensions DisableDelayedExpansion

set "KOD=1"
set "ESKI_CP="
for /f "tokens=2 delims=:" %%c in ('chcp') do set "ESKI_CP=%%c"
if defined ESKI_CP set "ESKI_CP=%ESKI_CP: =%"
if defined ESKI_CP set "ESKI_CP=%ESKI_CP:.=%"
chcp 65001 >nul

for %%I in ("%~dp0..") do set "DEPO=%%~fI"
set "KAYNAK_JAR=%DEPO%\target\acil-servis-0.1.0-tek.jar"
set "CIKTI_KLASORU=%DEPO%\docs\indir"
set "CIKTI=%CIKTI_KLASORU%\acil-servis.jar"

java -version >nul 2>&1
if not errorlevel 1 goto java_var
echo HATA: java bulunamadı. JDK 17 ya da daha yenisini kurun.
goto hata
:java_var

pushd "%DEPO%" || goto hata
REM Eski tek dosya kalmasın: üretim başarısız olursa eski dosya yanlışlıkla kopyalanmaz.
if exist "%KAYNAK_JAR%" del /q "%KAYNAK_JAR%"
call mvnw.cmd -q -B -Ptekdosya package
if errorlevel 1 goto maven_hatasi
popd

if exist "%KAYNAK_JAR%" goto jar_var
echo HATA: %KAYNAK_JAR% üretilmedi.
goto hata
:jar_var

if not exist "%CIKTI_KLASORU%\" mkdir "%CIKTI_KLASORU%" || goto hata
copy /y "%KAYNAK_JAR%" "%CIKTI%" >nul || goto hata
for %%A in ("%CIKTI%") do echo Tamam: %CIKTI% (%%~zA bayt)
echo Denemek için: java -jar "%CIKTI%" sunum
set "KOD=0"
goto bitir

:maven_hatasi
popd
echo HATA: Maven tek dosyayı üretemedi.
goto hata

:hata
set "KOD=1"

:bitir
if defined ESKI_CP chcp %ESKI_CP% >nul
endlocal & exit /b %KOD%
