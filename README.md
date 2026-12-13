# SMART HOME TV – startovní Android projekt

Cíl: Strong LEAP-S3 / Android TV, Android 14.

## Obsah první kostry
- TV domovská obrazovka s ovládáním D-pad/OK/Zpět
- spuštění Kodi a hledání Prima+/Oneplay podle názvu mezi nainstalovanými aplikacemi
- seznam ostatních nainstalovaných aplikací
- základní přepínání akcentní barvy
- deklarace aplikace jako možného HOME launcheru (uživatel musí vybrat výchozí domovskou aplikaci v systému)

## Co zatím není hotové
- APK není předkompilované; tento balíček obsahuje zdrojový Android Studio projekt.
- Počasí a novinky jsou zatím pouze zástupné panely.
- Tapo C200 a IKEA TRÅDFRI zatím zobrazují konfigurační informace; jejich lokální protokoly a přesné přihlašovací údaje je nutné doplnit a otestovat.
- Nastavení vzhledu zatím mění akcentní barvu pouze během běhu; ukládání nastavení a vlastní obrázek pozadí budou další krok.
- Identifikátory aplikací Prima+ a Oneplay se mohou lišit podle instalované verze/regionu; aplikace lze spustit přes seznam „Moje aplikace“.

## Sestavení
1. Otevři složku projektu v Android Studio (verze podporující AGP 8.7.3).
2. Nech Gradle provést synchronizaci.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Nainstaluj APK do LEAP-S3.
5. Pro použití jako domovská obrazovka vyber SMART HOME TV v nastavení výchozí aplikace Domů, pokud to firmware dovolí.

Poznámka: projekt používá standardní Android Views bez Compose, aby byl startovní základ co nejlehčí.

## Cloud sestavení bez vlastního počítače
Projekt obsahuje GitHub Actions workflow `.github/workflows/build-apk.yml`.
Po nahrání celého projektu do GitHub repozitáře lze na kartě Actions spustit
workflow „Build SMART HOME TV APK“. Po dokončení běhu se v části Artifacts
objeví `SmartHomeTV-debug`, ze kterého lze stáhnout APK. GitHub účet a
veřejný nebo soukromý repozitář jsou potřeba; soukromý repozitář je vhodnější.
