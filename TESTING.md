# Test- und Freigabedokumentation

## Tatsächlicher Status dieser Umgebung

Am 24.12.2026 wurden die Unit-Testquellen angelegt, aber kein erfolgreicher Gradle-/APK-Build ausgeführt.
Ursachen: Kein Android-SDK 35 und keine erreichbare Google-Repository-Auflösung in der Build-Umgebung.
Eine JDK-17-Installation wurde ergänzt; ein APK darf nicht als erfolgreich geprüft bezeichnet werden.

Die Unit-Testklasse `TimeCalculationsTest` prüft normale Tage, mehrere Blöcke, Pausen, unvollständige/doppelte Buchungen, Nachtschichten, DST, Sollstunden, rotierende Pläne, NRW-Feiertage, Abwesenheiten, gesetzliche Pausenwarnungen und Synchronisierungskonflikte.

Der Instrumentationstest `MigrationTest` prüft die Room-Migration 1 zu 2.

Vor Release ausführen:

```bash
./gradlew test
./gradlew connectedAndroidTest
./gradlew lint
./gradlew assembleDebug assembleRelease
apksigner verify --verbose app/build/outputs/apk/release/app-release.apk
```

Die Geräteprüfung umfasst mindestens:

1. Arbeitsbeginn, Pause, Pause Ende, Feierabend.
2. Mehrere Arbeitsblöcke am selben Tag.
3. Nachtschicht über Mitternacht.
4. Geräte-Neustart mit erhaltenem lokalen Status.
5. JSON-Backup und Wiederherstellung.
6. CSV-, XLSX- und PDF-Export.
7. Flugmodus für Offlinebetrieb.
8. App-Update über die Migration 1 zu 2.
9. Samsung Galaxy S23, Android 17/One UI 9.0.
