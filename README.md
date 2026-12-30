# WidgetForge 2.4

České widgety a přehledy pro Android 14 a novější. [Stáhnout podepsané APK](apk/WidgetForge-2.4.apk?raw=true)

## Widgety

Verze 2.4 využívá prostor po řádcích. Na širších widgetech se aplikace rozdělí do dvou sloupců. Vedlejší zdravotní údaje s dostupným měřením mají přednost. Vlastní sestava zachovává zvolené pořadí.

**Obrazovka a aplikace** spojuje odhad dnešního času u odemčené obrazovky s časy jednotlivých aplikací. Ve větším rozměru ukazuje také počet odemknutí a hodinový graf. Celkový čas zahrnuje i plochu a systémové rozhraní.


Ve výběru Androidu je 21 sestav. Velikost změníš podržením na ploše. Výběr Moje kombinace dovoluje 2 až 8 položek. Menší rozměr zachovává první údaje. Větší rozměr přidá další řádky, graf nebo žebříček podle sestavy. Náhledy používají smyšlená data.

Klepnutím na widget otevřeš kartu Zdraví nebo Využití. Pro změnu obsahu a motivu widget podrž a klepni na ozubené kolečko. Na vyšších kartách slouží šipka vpravo dole k obnově. Systém plánuje obnovu po 15 minutách i po restartu, ale může ji odložit. Zdraví potřebuje samostatné oprávnění ke čtení na pozadí.


## Vzhled a nastavení

Na spodní liště přepínej mezi kartami Zdraví, Využití a Nastavení. Šest palet pochází z NewsForge a AudioForge. Motiv může také sledovat světlý a tmavý režim systému. Zvol úvodní kartu, hustotu rozložení, grafy a viditelné skupiny. U widgetů lze nastavit vlastní motiv nebo vzhled aplikace a společné krytí pozadí.

## Zálohování předvoleb

V Nastavení zvol Uložit novou zálohu. Ve správci souborů vyber dostupné úložiště. Pokud podporuje trvalý přístup k dokumentu, můžeš zálohu ručně aktualizovat a odpojit. Odpojení soubor nesmaže.

Pro pCloud a OneDrive lze také použít sdílení do nainstalované aplikace. Při obnově otevři soubor přes správce souborů nebo ho nejdřív stáhni. Před potvrzením se zobrazí náhled předvoleb. Přímé přihlášení ke cloudu ani automatická synchronizace nejsou součástí aplikace.

Záloha obsahuje vzhled, cíle, limit, úvodní kartu, řazení, krytí, grafy a viditelnost skupin. Neobsahuje naměřené hodnoty, historii aplikací, přístupy ani konfiguraci jednotlivých widgetů.

## Zdraví

V pěti skupinách lze vybrat až 33 ukazatelů včetně spánku, tréninku, energie, tepu, SpO₂, tlaku, hmotnosti a živin. Klepnutím na kartu zobrazíš denní údaje za týden a dostupné zdroje. Spánek se rozděluje podle půlnoci. Pomlčka značí chybějící údaje. Rozsah závisí na zdroji a oprávněních.

## Využití

Zvol den v grafu. Přehled ukazuje odhad času v aplikacích, počty otevření a odemknutí, kategorie a hodinový graf. Detail aplikace obsahuje nejdelší úsek a denní součty. Orientační limit používání neblokuje. Systém může starší události vymazat.

## První spuštění

1. V aplikaci povol vybrané údaje z Health Connect a případně čtení na pozadí.
2. Pro čas v aplikacích povol přístup ke statistikám využití.
3. Podrž prázdné místo na ploše a vyber Widgety → WidgetForge. Zvol obsah a motiv. Velikost uprav na ploše podle možností launcheru (2 × 1 až 5 × 4).

Kroky a vzdálenost se sčítají od půlnoci. Tep a SpO₂ ukazují poslední dostupné měření za sedm dní. Časy aplikací jsou odhady podle událostí v popředí. Android může plánovanou obnovu po 15 minutách odložit.

Huawei Health lze propojit přes samostatnou službu Health Sync a Health Connect. Přímé napojení na Huawei Health Kit není součástí verze 2.4.

WidgetForge ukládá přehled lokálně a nemá oprávnění k internetu. Na ploše mohou údaje vidět další lidé.

## Sestavení na Linuxu

Použij JDK 17 nebo 21, zip, Android SDK Platform 36 a Build Tools 36.0.0. Nastav ANDROID_HOME na kořen SDK. Pro vlastní testovací podpis použij nový klíč mimo repozitář.

```bash
export KEYSTORE="$HOME/widgetforge-test.p12"
keytool -genkeypair -keystore "$KEYSTORE" -alias widget -keyalg RSA -validity 10000 -dname CN=WidgetForge
read -rsp 'Heslo ke klíči: ' PASS
export PASS
bash build.sh
unset PASS
```

Výsledkem je out/WidgetForge-2.4.apk. APK s jiným klíčem nelze instalovat jako aktualizaci původní verze.

Pro Android App Bundle nastav navíc BUNDLETOOL na cestu k souboru bundletool-all-1.18.2.jar a místo build.sh spusť bundle.sh s nastaveným heslem PASS. Alias klíče je widget, případně ho lze změnit přes ALIAS.

## Testy předvoleb a výpočtu času

```bash
javac -d out/test src/Timeline.java src/SettingsFile.java tests/TimelineTest.java tests/SettingsTest.java
java -ea -cp out/test cz.krovak.widgetforge.SettingsTest
java -ea -cp out/test cz.krovak.widgetforge.TimelineTest
```

Ověření na fyzickém telefonu s hodinkami zatím chybí.
