# Mobile PC Gaming (protótipo 0.1.0)

App Android (Kotlin + Jetpack Compose) — base para rodar jogos de PC da Steam localmente.
O ícone do app é a imagem enviada (adaptive icon em `res/mipmap-*`; logo in-app em `res/drawable-nodpi/logo.png`).

## O que existe nesta versão
- Login Steam via OpenID oficial (Custom Tab; a senha nunca passa pelo app) + fallback manual por SteamID64
- Verificação de posse de Cult of the Lamb (AppID 1313140) pela Web API oficial, com a chave do próprio usuário
- Configurações salvas por jogo (resolução, meta de FPS), histórico, diagnóstico do aparelho e relatório de compatibilidade
- **Não existe ainda**: Wine/Box64/DXVK, download do jogo, execução. O botão "Jogar" fica desativado de propósito.

## Como gerar o APK
**A) Android Studio:** File > Open nesta pasta, aguarde o Sync e use Build > Build APK(s).
**B) Linha de comando** (JDK 17 + Android SDK 34 + Gradle 8.9): `gradle :app:assembleDebug`
   → `app/build/outputs/apk/debug/app-debug.apk`
**C) GitHub Actions:** suba esta pasta num repositório; o workflow `.github/workflows/build.yml` gera o APK em Actions > Artifacts.

Instale o APK (permita "fontes desconhecidas") e teste.

## Pontos a validar no seu teste
1. O navegador retorna ao app após o login Steam (esquema `mpcg://steam-callback`)? Se não, use o SteamID64.
2. Verificação de posse com chave de API + lista de jogos pública.
3. Ícone e nome do app na tela inicial.
