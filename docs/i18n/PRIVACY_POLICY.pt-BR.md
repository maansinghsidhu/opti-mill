# Política de Privacidade — OptiMill (`com.northfield.optimill`)

**Data de Vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contato:** maanindersinghsidhu@gmail.com  
**Referência Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#opti-mill

## 1. Processamento óptico local
O OptiMill calcula a distância interpupilar (DP), simetria monocular OD/OS, altura de segmento progressivo e proporções de ajuste ANSI da armação inteiramente no seu dispositivo. Nenhum registro de conta é necessário e nenhum SDK de publicidade ou análise comportamental de terceiros está embutido no OptiMill.

## 2. Acesso à câmera e seletor de fotos
- **Seletor de fotos do Android:** Concede acesso de leitura de uso único estritamente à imagem única que você decidir carregar na mesa de calibração ou scanner de receitas.
- **Câmera (`android.permission.CAMERA`):** Usada exclusivamente quando você escolhe explicitamente capturar uma foto de calibração ou receita. As fotos permanecem na memória volátil ou armazenamento local do aplicativo, a menos que você invoque explicitamente uma ação de exportação ou sincronização Pro na nuvem.

## 3. Serviços Pro Opcionais
- **Google Play Billing:** Assinaturas e compras vitalícias são processadas com segurança pelo Google Play.
- **OCR de receitas Gemini 2.5 Flash (Pro):** Quando você aciona o OCR de receitas ou hastes, apenas o texto da receita enviado ou a foto selecionada são transmitidos via Firebase AI Logic para analisar parâmetros ópticos estruturados.
- **Cofre óptico em nuvem opcional (Pro):** Se você optar por entrar com o Google Credential Manager nos ajustes do laboratório, seus perfis ópticos são armazenados sob o seu registro de usuário no Cloud Firestore (`users/{uid}`). Você pode sair ou excluir perfis a qualquer momento.

## 4. Exportação e exclusão de dados
Você pode exportar suas medições como texto simples, CSV ou em folhas PDF prontas para ópticas, ou excluir perfis salvos diretamente na aba Cofre. Para exclusão de dados ou dúvidas de suporte, envie um e-mail para maanindersinghsidhu@gmail.com.
