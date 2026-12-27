# Informativa sulla privacy — HangCraft (`com.northfield.hangcraft`)

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo registrato:** 89 Queens Head Road, Birmingham, Regno Unito  
**Email di contatto:** maanindersinghsidhu@gmail.com  
**URL informativa online:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 1. Impegno offline-first &amp; Zero tracciamento
HangCraft è progettato per eseguire misurazioni centrali di pareti a galleria, allineamento della linea di vista museale a 57 pollici, calcoli delle coordinate dei chiodi per denti di sega/cavo/anello a D e condivisione dei progetti **100% offline** con **zero SDK pubblicitari** e **zero analisi comportamentali di terze parti**.

## 2. Permessi del dispositivo e selettore foto
- **Fotocamera (`android.permission.CAMERA`):** Utilizzata esclusivamente quando abiliti lo sfondo parete CameraX in tempo reale opzionale per la calibrazione ottica della scala. I fotogrammi della fotocamera rimangono rigorosamente nella memoria volatile del dispositivo e non vengono mai registrati o caricati.
- **Selettore foto Android &amp; Share Target:** Le foto d'arte che selezioni o condividi in HangCraft sono accessibili tramite URI di contenuto con ambito Android e rimangono localmente sul tuo dispositivo.

## 3. Funzionalità cloud Pro opzionali
- **Google Play Billing:** Gli abbonamenti e gli sblocchi a vita sono elaborati direttamente da Google Play. HangCraft non raccoglie né memorizza mai i dati della tua carta di pagamento.
- **Accesso Google opzionale &amp; Sincronizzazione Firebase Firestore:** Solo se effettui esplicitamente l'accesso all'interno delle Impostazioni studio &amp; Sincronizzazione, i tuoi progetti di pareti salvati vengono crittografati in transito e archiviati nel tuo spazio di lavoro Firestore privato isolato per tenant (`fleet-02-maani` / database `hang-craft`), in modo da poter eseguire il backup e il ripristino sui tuoi dispositivi.
- **Curatore pareti Gemini 2.5 Flash opzionale (Pro):** Solo quando tocchi esplicitamente "Critica parete" o "Analizza foto stanza", le dimensioni della parete selezionate e la foto della stanza opzionale vengono inviate a Google Gemini tramite Firebase AI Logic esclusivamente per restituire raccomandazioni di layout e passe-partout.

## 4. Conservazione ed eliminazione dei dati
Tutti i progetti di pareti locali risiedono nel database Room privato del tuo dispositivo e possono essere eliminati o esportati come JSON in qualsiasi momento. Per richiedere l'eliminazione dei record di pareti opzionali sincronizzati sul cloud, invia un'email a `maanindersinghsidhu@gmail.com`.
