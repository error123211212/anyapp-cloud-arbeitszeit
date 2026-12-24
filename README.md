# Arbeitszeit

Native Android-Anwendung zur persönlichen Arbeitszeiterfassung mit Kotlin, Jetpack Compose und Room.

## Inhalt

- Startseite mit Arbeitsbeginn, Pause und Feierabend
- Mehrere Arbeitsblöcke und Pausen pro Tag
- Nachtschichtmodus, Sollstunden und individuelle Sollzeiten
- NRW-Feiertage
- Urlaub, Krankheit und Freizeitausgleich
- Änderungshistorie für jede Korrektur
- CSV-, XLSX- und PDF-Export
- lokale JSON-Vollsicherung inklusive Originaldaten und Historie
- optionaler Firebase/Firestore-Sync
- WorkManager-Erinnerungen

Die lokale Room-Datenbank ist die primäre Datenquelle. Cloud-Daten werden nur mit eindeutigem Revision-Key synchronisiert; Konflikte werden mit einem letzten Änderungszeitpunkt aufgelöst. Die Cloud wird nie stillschweigend als lokale Löschquelle verwendet.

## Voraussetzungen

- Android Studio Ladybug oder neuer
- JDK 17
- Android SDK 35
- Ein Emulator oder Gerät mit Android 8.0 (API 26) oder neuer

## Build

```bash
./gradlew assembleDebug
./gradlew test
./gradlew connectedAndroidTest
./gradlew assembleRelease
```

Das Debug-APK liegt unter `app/build/outputs/apk/debug/app-debug.apk`.

## Signierte Release-APK

Keystore einmalig erstellen:

```bash
keytool -genkeypair -v -keystore arbeitszeit-release.jks \
  -storetype PKCS12 -alias arbeitszeit -keyalg RSA -keysize 3072 -validity 10000
```

Build mit Umgebungsvariablen:

```bash
export ANDROID_KEYSTORE=/absolute/path/arbeitszeit-release.jks
export ANDROID_KEYSTORE_PASSWORD='...'
export ANDROID_KEY_ALIAS='arbeitszeit'
export ANDROID_KEY_PASSWORD='...'
./gradlew clean assembleRelease
```

Die signierte Datei liegt unter `app/build/outputs/apk/release/app-release.apk`. Keystore und Passwörter niemals ins Repository eintragen.

## Firebase optional

Ohne Firebase funktioniert die App vollständig offline. Für Google-Anmeldung und Firestore:

1. Firebase-Projekt erstellen und Android-App mit Paketname `de.anyapp.arbeitszeit` registrieren.
2. `google-services.json` in `app/` legen.
3. In `app/build.gradle.kts` das Plugin `com.google.gms.google-services` aktivieren.
4. Google Authentication und Firestore in Firebase freischalten.

Spark bleibt das kostenlose Starttarifniveau; die App ändert Tarife niemals automatisch.

## Zeitzonen und Berechnung

Alle gespeicherten Zeitpunkte sind `Instant`/Epoch-Zeitpunkte. Die Darstellung erfolgt in `Europe/Berlin`. Pausen werden nur aus echten Pausenbuchungen berechnet und nie erfunden. Nachtintervalle können getrennt oder dem Starttag zugeordnet ausgewertet werden. Sommer-/Winterzeit wird über echte Instant-Dauern behandelt.
