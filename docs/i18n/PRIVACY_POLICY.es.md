# Política de privacidad — HangCraft (`com.northfield.hangcraft`)

**Fecha de entrada en vigor:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo de contacto:** maanindersinghsidhu@gmail.com  
**URL de la política en línea:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 1. Compromiso offline-first y sin rastreo
HangCraft está diseñado para ejecutar la medición central de muros de galería, la alineación de la línea central de museo a 57 pulgadas, el cálculo de coordenadas de clavos para dientes de sierra/cable/anillas D y compartir planos **100% sin conexión** con **cero SDKs de publicidad** y **cero análisis de comportamiento de terceros**.

## 2. Permisos del dispositivo y selector de fotos
- **Cámara (`android.permission.CAMERA`):** Se utiliza exclusivamente cuando habilitas el fondo de cámara en vivo opcional de CameraX para la calibración óptica de escala. Los fotogramas de la cámara permanecen estrictamente en la memoria volátil del dispositivo y nunca se graban ni se suben.
- **Selector de fotos de Android y objetivo para compartir:** Las fotos de arte que elijas o compartas en HangCraft se consultan mediante URI de contenido con ámbito de Android y permanecen localmente en tu dispositivo.

## 3. Funciones opcionales en la nube Pro
- **Google Play Billing:** Las suscripciones y desbloqueos de por vida son procesados directamente por Google Play. HangCraft nunca recopila ni almacena los datos de tu tarjeta de pago.
- **Inicio de sesión opcional con Google y sincronización con Firebase Firestore:** Solo si inicias sesión explícitamente en los Ajustes de estudio y sincronización, tus proyectos de muros guardados se cifran en tránsito y se almacenan en tu espacio de trabajo privado aislado por inquilino en Firestore (`fleet-02-maani` / base de datos `hang-craft`) para que puedas respaldar y restaurar en tus propios dispositivos.
- **Curador de muros Gemini 2.5 Flash opcional (Pro):** Solo cuando tocas explícitamente "Criticar muro" o "Analizar foto de la habitación", las dimensiones del muro seleccionadas y la foto opcional de la habitación se envían a Google Gemini a través de Firebase AI Logic únicamente para devolver recomendaciones de diseño y passe-partout.

## 4. Retención y eliminación de datos
Todos los proyectos de muros locales residen en la base de datos Room privada de tu dispositivo y se pueden eliminar o exportar como JSON en cualquier momento. Para solicitar la eliminación de registros de muros opcionales sincronizados en la nube, envía un correo a `maanindersinghsidhu@gmail.com`.
