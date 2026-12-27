# HangCraft (`com.northfield.hangcraft`)

HangCraft ist ein professionelles Offline-First-Galeriewand-Layoutstudio und ein präziser Nagelkoordinaten-Rechner für Android, entwickelt für organische Downloads ohne Marketing.

## Architektur &amp; Funktionen

- **Spatial Pan/Zoom Canvas Studio**: Erstellt mit Jetpack Compose-Grafiken und Multitouch-Gestenerkennungen, sodass Benutzer gerahmte Kunstwerke mit pixelgenauer Präzision auf anpassbaren Wandabmessungen anordnen können.
- **Museums-57-Zoll-Augenhöhen-Mittellinien-Regel**: Berechnet automatisch optimale Aufhängungshöhen basierend auf professionellen Galeriestandards (57 Zoll / 145 cm vom Boden bis zur Rahmenmitte).
- **Hardware-Nagelkoordinaten-Engine**: Präzise mathematische Versatzmodelle für Sägezahnaufhänger, Drahtseile, D-Ring-Halterungen und Doppelpunkt-Klammern. Gibt sofort exakte X/Y-Nagelkoordinaten relativ zur oberen linken Ecke der Wand oder zum Boden aus.
- **Kamera-Wandkalibrierung**: Verwendet CameraX und Referenzmessobjekte (Kreditkarte, Maßband oder AR-Marker), um exakte Wandskalenverhältnisse zu kalibrieren.
- **Gemini 2.5 Flash Wall Curator Pro**: KI-Layoutvorschläge auf dem Gerät / in der Cloud und Empfehlungen zur Harmonie der Rahmenfarbpalette.
- **1:1 Bohr-PDF-Blaupausenexport**: Generiert druckbare Bohrschablonen im Originalmaßstab, die direkt an die Wand geklebt werden können.
- **Play Billing v8 Pro Tier &amp; optionale Firebase Cloud-Synchronisierung**: Unterstützt sowohl lokale Offline-Speicherung über Room als auch eine optionale sichere Mandantensynchronisierung über Firebase Firestore (`maani-apps`).

## Duale Varianten (Flavors)
- `foss`: 100% Open-Source, null Analysen, null Tracker, null proprietäre SDKs.
- `play`: Beinhaltet Google Credential Manager OAuth, Firebase Auth und Play Billing-Unterstützung.

## Datenschutzrichtlinie
[Datenschutzrichtlinie](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## Lizenz
Apache License 2.0 - Copyright 2026 Northfield Software LTD
