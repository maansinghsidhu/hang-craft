# HangCraft (`com.northfield.hangcraft`)

HangCraft est un studio professionnel de conception de murs de galerie axé sur le mode hors-ligne et un calculateur de coordonnées de clous de précision pour Android, conçu pour des téléchargements organiques sans marketing.

## Architecture et fonctionnalités

- **Studio sur toile avec panoramique et zoom spatial** : Construit avec les graphiques Jetpack Compose et des détecteurs de gestes multitouch, permettant aux utilisateurs d'agencer des œuvres encadrées avec une précision au pixel près sur des dimensions de mur personnalisables.
- **Règle de la ligne de regard de musée à 57 pouces** : Calcule automatiquement les hauteurs d'accrochage optimales selon les normes professionnelles des galeries (57 pouces / 145 cm du sol au centre du cadre).
- **Moteur de coordonnées de quincaillerie et de clous** : Modèles mathématiques de décalage précis pour les attaches en dent de scie, les câbles de suspension, les supports à anneau en D et les cales à double point. Affiche instantanément les coordonnées X/Y exactes des clous par rapport au coin supérieur gauche du mur ou au sol.
- **Calibrage de mur par caméra** : Utilise CameraX et des objets de mesure de référence (carte de crédit, ruban à mesurer ou marqueurs AR) pour calibrer les rapports exacts de l'échelle du mur.
- **Curateur de murs Gemini 2.5 Flash Pro** : Suggestions de disposition par IA sur l'appareil / dans le cloud et recommandations d'harmonie de palette de couleurs pour les cadres.
- **Exportation de PDF de perçage 1:1** : Génère des gabarits de perçage imprimables à l'échelle réelle qui peuvent être collés directement sur le mur.
- **Niveau Pro Play Billing v8 et synchronisation cloud Firebase facultative** : Prend en charge à la fois le stockage local hors ligne via Room et la synchronisation sécurisée facultative par locataire via Firebase Firestore (`maani-apps`).

## Deux versions (Flavors)
- `foss` : 100 % open-source, zéro analyse, zéro traqueur, zéro SDK propriétaire.
- `play` : Inclut Google Credential Manager OAuth, Firebase Auth et la prise en charge de Play Billing.

## Politique de confidentialité
[Politique de confidentialité](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## Licence
Licence Apache 2.0 - Copyright 2026 Northfield Software LTD
