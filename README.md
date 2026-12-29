# WidgetForge 1.0

České widgety pro Android 14 a novější. [Stáhnout podepsané APK](apk/WidgetForge-1.0.apk?raw=true)

## První spuštění

1. V aplikaci povol vybrané údaje z Health Connect a případně čtení na pozadí.
2. Pro čas v aplikacích povol přístup ke statistikám využití.
3. Podrž prázdné místo na ploše a vyber Widgety → WidgetForge. Zvol obsah a světlý nebo tmavý motiv. Velikost uprav na ploše podle možností launcheru (2 × 1 až 5 × 4).

Kroky a vzdálenost se sčítají od půlnoci. Tep a SpO₂ ukazují poslední dostupné měření za sedm dní. Časy aplikací jsou odhady podle událostí v popředí. Android může plánovanou obnovu po 15 minutách odložit.

Huawei Health lze propojit přes samostatnou službu Health Sync a Health Connect. Přímé napojení na Huawei Health Kit není součástí verze 1.0.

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

Výsledkem je out/WidgetForge-1.0.apk. APK s jiným klíčem nelze instalovat jako aktualizaci původní verze.
