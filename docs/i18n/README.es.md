# HangCraft (`com.northfield.hangcraft`)

HangCraft es un estudio profesional de diseño de muros de galería y calculadora de coordenadas de clavos con enfoque offline-first para Android, diseñado para descargas orgánicas sin marketing.

## Arquitectura y características

- **Estudio de lienzo con paneo y zoom espacial**: Construido con gráficos de Jetpack Compose y detectores de gestos multitáctil, permitiendo a los usuarios organizar arte enmarcado con precisión de píxel en dimensiones de muro personalizables.
- **Regla de la línea central de museo a 57 pulgadas**: Calcula automáticamente las alturas óptimas para colgar según los estándares profesionales de galerías (57 pulgadas / 145 cm desde el suelo hasta el centro del marco).
- **Motor de coordenadas de herrajes y clavos**: Modelos matemáticos de desplazamiento preciso para colgadores de dientes de sierra, ganchos de cable, soportes de anilla D y tacos de doble punto. Muestra al instante las coordenadas exactas X/Y de los clavos relativas a la esquina superior izquierda del muro o al suelo.
- **Calibración de muro con cámara**: Utiliza CameraX y objetos de medición de referencia (tarjeta de crédito, cinta métrica o marcadores AR) para calibrar las proporciones exactas de la escala del muro.
- **Curador de muros Gemini 2.5 Flash Pro**: Sugerencias de diseño de IA en el dispositivo / nube y recomendaciones de armonía de paleta de colores para marcos.
- **Exportación de PDF de perforación 1:1**: Genera plantillas de perforación imprimibles a escala real que se pueden pegar directamente en la pared.
- **Nivel Pro Play Billing v8 y sincronización opcional en la nube con Firebase**: Compatible con almacenamiento local sin conexión mediante Room y sincronización segura opcional por inquilino mediante Firebase Firestore (`maani-apps`).

## Dos sabores (Flavors)
- `foss`: 100% código abierto, cero análisis, cero rastreadores, cero SDKs propietarios.
- `play`: Incluye Google Credential Manager OAuth, Firebase Auth y compatibilidad con Play Billing.

## Política de privacidad
[Política de privacidad](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## Licencia
Licencia Apache 2.0 - Copyright 2026 Northfield Software LTD
