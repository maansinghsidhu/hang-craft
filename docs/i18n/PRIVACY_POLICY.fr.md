# Politique de confidentialité — HangCraft (`com.northfield.hangcraft`)

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de contact :** maanindersinghsidhu@gmail.com  
**URL de la politique en ligne :** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 1. Engagement hors-ligne et zéro traçage
HangCraft est conçu pour exécuter la mesure centrale des murs de galerie, l'alignement de la ligne de regard de musée à 57 pouces, les calculs de coordonnées de clous pour les attaches en dent de scie, câbles et anneaux en D, ainsi que le partage de plans **100 % hors-ligne** avec **zéro SDK publicitaire** et **zéro analyse comportementale tierce**.

## 2. Permissions de l'appareil et sélecteur de photos
- **Caméra (`android.permission.CAMERA`) :** Utilisée exclusivement lorsque vous activez le fond de caméra en direct CameraX facultatif pour le calibrage optique de l'échelle. Les images de la caméra restent strictement dans la mémoire volatile de l'appareil et ne sont jamais enregistrées ni téléchargées.
- **Sélecteur de photos Android & Cible de partage :** Les photos d'art que vous choisissez ou partagez dans HangCraft sont consultées via des URI de contenu ciblées d'Android et restent stockées localement sur votre appareil.

## 3. Fonctionnalités cloud Pro facultatives
- **Google Play Billing :** Les abonnements et les déblocages à vie sont traités directement par Google Play. HangCraft ne collecte ni ne stocke jamais les détails de votre carte de paiement.
- **Connexion Google facultative & Synchronisation Firebase Firestore :** Uniquement si vous vous connectez explicitement dans les Paramètres du studio et synchronisation, vos projets de murs enregistrés sont cryptés en transit et stockés dans votre espace de travail privé isolé par locataire sur Firestore (`fleet-02-maani` / base de données `hang-craft`) afin que vous puissiez effectuer des sauvegardes et des restaurations sur vos propres appareils.
- **Curateur de murs Gemini 2.5 Flash facultatif (Pro) :** Uniquement lorsque vous touchez explicitement « Critiquer le mur » ou « Analyser la photo de la pièce », les dimensions de mur sélectionnées et la photo de pièce facultative sont envoyées à Google Gemini via Firebase AI Logic dans le seul but de renvoyer des recommandations de disposition et de passe-partout.

## 4. Conservation et suppression des données
Tous les projets de murs locaux résident dans la base de données Room privée de votre appareil et peuvent être supprimés ou exportés au format JSON à tout moment. Pour demander la suppression des enregistrements de murs facultatifs synchronisés dans le cloud, envoyez un e-mail à `maanindersinghsidhu@gmail.com`.
