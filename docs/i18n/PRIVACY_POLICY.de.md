# Datenschutzrichtlinie — HangCraft (`com.northfield.hangcraft`)

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Eingetragene Adresse:** 89 Queens Head Road, Birmingham, UK  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Online-Richtlinien-URL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 1. Offline-First &amp; Null-Tracking-Verpflichtung
HangCraft wurde entwickelt, um zentrale Galeriewand-Messungen, die 57-Zoll-Augenhöhen-Mittellinienausrichtung, Nagelkoordinatenberechnungen für Sägezahn/Draht/D-Ring und das Teilen von Blaupausen **100% offline** mit **null Werbe-SDKs** und **null Verhaltensanalysen von Drittanbietern** durchzuführen.

## 2. Geräteeerechtigungen &amp; Fotoauswahl
- **Kamera (`android.permission.CAMERA`):** Wird ausschließlich verwendet, wenn du den optionalen Live-CameraX-Wandhintergrund für die optische Skalenkalibrierung aktivierst. Kamerabilder verbleiben streng im flüchtigen Gerätespeicher und werden niemals aufgezeichnet oder hochgeladen.
- **Android Fotoauswahl &amp; Share Target:** Kunstfotos, die du in HangCraft auswählst oder teilst, werden über bereichsbezogene Android-Inhalts-URIs aufgerufen und verbleiben lokal auf deinem Gerät.

## 3. Optionale Pro Cloud-Funktionen
- **Google Play Billing:** Abonnements und lebenslange Freischaltungen werden direkt von Google Play verarbeitet. HangCraft erfasst oder speichert niemals deine Zahlungskartendaten.
- **Optionaler Google-Login &amp; Firebase Firestore-Synchronisierung:** Nur wenn du dich explizit in den Studio-Einstellungen &amp; Synchronisierung anmeldest, werden deine gespeicherten Wandeinrichtungsprojekte während der Übertragung verschlüsselt und in deinem privaten, mandantenisolierten Firestore-Arbeitsbereich (`fleet-02-maani` / Datenbank `hang-craft`) gespeichert, damit du sie geräteübergreifend sichern und wiederherstellen kannst.
- **Optionaler Gemini 2.5 Flash Wand-Kurator (Pro):** Nur wenn du explizit auf „Wand kritisieren“ oder „Zimmerfoto analysieren“ tippst, werden deine ausgewählten Wandabmessungen und das optionale Zimmerfoto über Firebase AI Logic an Google Gemini gesendet, ausschließlich um Layout- und Passepartout-Empfehlungen zurückzugeben.

## 4. Datenaufbewahrung &amp; Löschung
Alle lokalen Wandprojekte befinden sich in der privaten Room-Datenbank deines Geräts und können jederzeit gelöscht oder als JSON exportiert werden. Um die Löschung optionaler, in der Cloud synchronisierter Wanddatensätze zu beantragen, sende eine E-Mail an `maanindersinghsidhu@gmail.com`.
