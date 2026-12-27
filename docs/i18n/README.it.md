# HangCraft (`com.northfield.hangcraft`)

HangCraft è uno studio professionale per la progettazione di pareti a galleria con approccio offline-first e calcolatore di coordinate per chiodi per Android, progettato per download organici senza marketing.

## Architettura &amp; Funzionalità

- **Studio con tela panoramica e zoom spaziale**: Realizzato con grafica Jetpack Compose e rilevatori di gesti multitouch, consente agli utenti di disporre opere d'arte incorniciate con precisione al pixel su dimensioni di parete personalizzabili.
- **Regola della linea di vista museale a 57 pollici**: Calcola automaticamente le altezze di sospensione ottimali in base agli standard professionali delle gallerie (57 pollici / 145 cm dal pavimento al centro della cornice).
- **Motore di coordinate per ferramenta e chiodi**: Modelli matematici di offset preciso per ganci a denti di sega, cavi metallici, staffe ad anello a D e tasselli a doppio punto. Restituisce istantaneamente le coordinate esatte X/Y dei chiodi rispetto all'angolo superiore sinistro della parete o al pavimento.
- **Calibrazione della parete tramite fotocamera**: Utilizza CameraX e oggetti di misurazione di riferimento (carta di credito, metro a nastro o marker AR) per calibrare le proporzioni esatte della scala della parete.
- **Curatore di pareti Gemini 2.5 Flash Pro**: Suggerimenti di layout basati su IA su dispositivo / cloud e consigli sull'armonia della palette di colori delle cornici.
- **Esportazione PDF di foratura 1:1**: Genera modelli di foratura stampabili in scala reale che possono essere applicati direttamente alla parete.
- **Livello Pro Play Billing v8 &amp; Sincronizzazione cloud Firebase opzionale**: Supporta sia l'archiviazione locale offline tramite Room sia la sincronizzazione sicura opzionale per tenant tramite Firebase Firestore (`maani-apps`).

## Doppie varianti (Flavors)
- `foss`: 100% open-source, zero analisi, zero tracker, zero SDK proprietari.
- `play`: Include Google Credential Manager OAuth, Firebase Auth e supporto a Play Billing.

## Informativa sulla privacy
[Informativa sulla privacy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## Licenza
Licenza Apache 2.0 - Copyright 2026 Northfield Software LTD
