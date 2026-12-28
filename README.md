<p align="center"><img src="logo.png" width="128" alt="Logo"></p>

# Ring Light

Android-App für das LED-Ringlicht von Xiaomi-Handys mit HyperOS. *by arduinodude456*

## Funktionen
- Dauerlicht, Blinken, Farbwechsel, Regenbogen, Atmen, Polizei, Zufall
- Tempo und Helligkeit regelbar
- Läuft im Hintergrund
- Leuchtring um die Frontkamera mit Schnellmenü

## Kompatibilität
Entwickelt für ein Xiaomi Redmi 17 (HyperOS 3). Die App nutzt den internen, nicht dokumentierten Dienst
`miui.lights.ILightsManager` und gibt sich ihm gegenüber als `com.android.camera` aus, weil er nur
wenige Absender annimmt. Auf anderen Geräten oder nach Updates funktioniert das möglicherweise nicht.
Kein Projekt von Xiaomi.

## Einrichten
1. APK installieren und öffnen.
2. Für den Kamera-Ring die Bedienungshilfe „Ringlicht Kameraleuchten“ aktivieren
   (ggf. vorher in der App-Info „Eingeschränkte Einstellungen zulassen“).
3. Akkusparer für die App auf „Keine Beschränkungen“ stellen.

Die Bedienungshilfe wird nur für das Overlay genutzt und liest keine Bildschirminhalte.

## Bauen
    ./build.sh
Pfade lassen sich über `ANDROID_JAR`, `DX` und `KEYSTORE` anpassen.
