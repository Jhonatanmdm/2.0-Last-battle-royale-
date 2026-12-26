# Last Stand Battle Royale

Aplicativo Android **nativo** em Kotlin + Jetpack Compose com motor 3D WebGL (Three.js) embutido em tela cheia imersiva.

> **Importante:** Este projeto **já é um projeto Android Gradle nativo** (não precisa de Capacitor). Ele mantém o nome **Last Stand Battle Royale** e o identificador exclusivo **`com.aistudio.lastbattleroyale.krvztp`**.

## Estrutura Principal
- `app/build.gradle.kts` — Configuração Android, dependências, `applicationId` e recursos 3D sem compressão (`.glb`, `.gltf`).
- `app/src/main/java/com/example/` — Código Kotlin/Compose (Lobby, Loja, Cofre, Passe de Elite, Ranqueada de 28 divisões, Eventos, Missões, HUD de partida).
- `app/src/main/assets/` — Motor 3D, mapa **Ilha Solaris**, texturas, áudio, veículos (`Opala Coupé`), personagens e modelos `.glb`.
- `.github/workflows/android-apk.yml` — Pipeline automática para compilar e disponibilizar o APK no GitHub Actions.

## Como gerar e baixar o APK usando apenas o celular

### 1. Enviar o projeto para o GitHub
1. No AI Studio, clique no botão **GitHub** (ou conecte sua conta) e envie este repositório para o seu GitHub.
2. Nenhuma senha, chave privada ou credencial secreta está hardcoded no código.

### 2. Iniciar a compilação pelo celular
1. Abra o repositório no navegador do celular (ou app GitHub).
2. Toque na aba **Actions**.
3. Selecione o workflow **Build Android APK** na lista.
4. Toque em **Run workflow** e confirme em **Run workflow** (verde).
5. Aguarde alguns minutos até aparecer o ícone de concluído (check verde).

### 3. Baixar e instalar o APK no Android
1. Dentro da execução concluída no GitHub Actions, role até a seção **Artifacts**.
2. Toque em **LastStandBattleRoyale-APK** para baixar o arquivo `.zip`.
3. No gerenciador de arquivos do celular, extraia o `.zip`.
4. Toque no arquivo `.apk` extraído para instalar (se o Android pedir, permita instalar apps dessa fonte).

## O que ainda pode ser configurado por você
- **Assinatura de loja (Play Store):** o workflow atual gera o **APK Debug** pronto para testes no celular. Para publicar uma versão Release na Google Play, configure seus segredos de keystore (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) no GitHub Secrets.
- **Firebase:** caso use login Google e Firestore no seu próprio repositório fora do AI Studio, verifique se o arquivo `app/google-services.json` corresponde ao seu projeto Firebase e adicione as impressões SHA-1/SHA-256 do keystore usado.

## Status de verificação
- A compilação Gradle local no ambiente de build é verificada antes de concluir cada alteração.
- A execução do workflow no GitHub Actions acontece após você enviar o repositório para o seu GitHub.
