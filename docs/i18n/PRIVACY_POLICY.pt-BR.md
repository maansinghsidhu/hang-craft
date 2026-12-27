# Política de privacidade — HangCraft (`com.northfield.hangcraft`)

**Data de vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de contato:** maanindersinghsidhu@gmail.com  
**URL da política online:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 1. Compromisso offline-first e sem rastreamento
O HangCraft foi criado para executar a medição central de paredes de galeria, alinhamento da linha central de museu de 57 polegadas, cálculo de coordenadas de pregos para dente de serra/cabo/argola D e compartilhamento de plantas **100% offline**, com **zero SDKs de publicidade** e **zero análises de comportamento de terceiros**.

## 2. Permissões do dispositivo e seletor de fotos
- **Câmera (`android.permission.CAMERA`):** Usada exclusivamente quando você ativa o fundo de câmera ao vivo opcional do CameraX para calibração óptica de escala. Os quadros da câmera permanecem estritamente na memória volátil do dispositivo e nunca são gravados ou enviados.
- **Seletor de fotos do Android e destino de compartilhamento:** As fotos de arte que você escolhe ou compartilha no HangCraft são acessadas por meio de URIs de conteúdo com escopo do Android e permanecem localmente no seu dispositivo.

## 3. Recursos opcionais de nuvem Pro
- **Google Play Billing:** Assinaturas e desbloqueios vitalícios são processados diretamente pelo Google Play. O HangCraft nunca coleta ou armazena os dados do seu cartão de pagamento.
- **Login opcional com o Google e sincronização com o Firebase Firestore:** Somente se você fizer login explicitamente nas Configurações do estúdio e sincronização, seus projetos de paredes salvos serão criptografados em trânsito e armazenados no seu espaço de trabalho privado isolado por locatário no Firestore (`fleet-02-maani` / banco de dados `hang-craft`), permitindo que você faça backup e restaure entre seus próprios dispositivos.
- **Curador de paredes Gemini 2.5 Flash opcional (Pro):** Somente quando você toca explicitamente em "Criticar parede" ou "Analisar foto do cômodo", as dimensões da parede selecionadas e a foto opcional do cômodo são enviadas ao Google Gemini via Firebase AI Logic exclusivamente para retornar recomendações de layout e passe-partout.

## 4. Retenção e exclusão de dados
Todos os projetos de paredes locais residem no banco de dados Room privado do seu dispositivo e podem ser excluídos ou exportados como JSON a qualquer momento. Para solicitar a exclusão de registros de paredes opcionais sincronizados na nuvem, envie um e-mail para `maanindersinghsidhu@gmail.com`.
