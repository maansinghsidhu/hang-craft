# HangCraft (`com.northfield.hangcraft`)

O HangCraft é um estúdio profissional de design de paredes de galeria com foco offline-first e calculadora de coordenadas de pregos para Android, projetado para downloads orgânicos sem marketing.

## Arquitetura e recursos

- **Estúdio de tela com panorâmica e zoom espacial**: Construído com gráficos do Jetpack Compose e detectores de gestos multitoque, permitindo que os usuários organizem arte emoldurada com precisão de pixel em dimensões de parede personalizáveis.
- **Regra da linha central de museu de 57 polegadas**: Calcula automaticamente as alturas ideais para pendurar com base nos padrões profissionais de galerias (57 polegadas / 145 cm do chão até o centro da moldura).
- **Mecanismo de coordenadas de ferragens e pregos**: Modelos matemáticos de deslocamento preciso para ganchos dente de serra, cabos de aço, suportes de argola D e travas de dois pontos. Exibe instantaneamente as coordenadas exatas X/Y dos pregos em relação ao canto superior esquerdo da parede ou ao chão.
- **Calibração de parede por câmera**: Utiliza o CameraX e objetos de medição de referência (cartão de crédito, frena métrica ou marcadores AR) para calibrar as proporções exatas da escala da parede.
- **Curador de paredes Gemini 2.5 Flash Pro**: Sugestões de layout de IA no dispositivo / nuvem e recomendações de harmonia de paleta de cores para molduras.
- **Exportação de PDF de perfuração 1:1**: Gera modelos de perfuração imprimíveis em escala real que podem ser colados diretamente na parede.
- **Nível Pro Play Billing v8 e sincronização opcional na nuvem com Firebase**: Suporta armazenamento local offline via Room e sincronização segura opcional por locatário via Firebase Firestore (`maani-apps`).

## Dois sabores (Flavors)
- `foss`: 100% código aberto, zero análises, zero rastreadores, zero SDKs proprietários.
- `play`: Inclui o Google Credential Manager OAuth, Firebase Auth e suporte ao Play Billing.

## Política de privacidade
[Política de privacidade](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## Licença
Licença Apache 2.0 - Copyright 2026 Northfield Software LTD
