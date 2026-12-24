---
name: verificar-ambiente-cloud
description: "Verifica o preparo da VM das sessões cloud do Claude Code no RenanRemote: hook SessionStart (.claude/hooks/session-start.sh + .claude/settings.json) que roda scripts/cloud-setup.sh (Java 17–21, Android SDK 34, espelho do Maven Central, Gradle wrapper) e o build que roda lá (./gradlew :core:test testDebugUnitTest assembleDebug). Use após mudar esses arquivos, os arquivos de build do Gradle, o job test do apk.yml, compileSdk/AGP ou a seção 'Ambiente cloud' do CLAUDE.md."
---
# Verificar ambiente cloud

## Cobre
- `scripts/cloud-setup.sh`, `.claude/hooks/session-start.sh`, `.claude/settings.json` (SessionStart, timeout 1200 s) e os arquivos de build (`settings.gradle.kts`, `build.gradle.kts`, `core/build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`).
- Como funciona: o hook roda o `cloud-setup.sh` só com `CLAUDE_CODE_REMOTE=true`, grava em `/tmp/cloud-setup.log`, cria `/tmp/cloud-setup.done` no sucesso e nunca trava a sessão. O script usa o Java 17–21 da imagem (sem ele, Temurin 17), instala em `~/.cloud-setup` o Android SDK (`platforms;android-<compileSdk>` + `build-tools;34.0.0`, de `dl.google.com`), grava um init script do Gradle em `~/.gradle/init.d/` com o espelho do Maven Central no Google Cloud, exporta `JAVA_HOME`, `ANDROID_HOME` e `ROBOLECTRIC_DEPENDENCY_REPO_URL` (no `$CLAUDE_ENV_FILE`, ou em `~/.cloud-setup/env.sh` quando rodado à mão) e termina com `./gradlew --version`.
- O espelho existe porque o Maven Central responde 429 para o IP de saída da VM (visto em 24/12/2026 no Gradle e no download do android-all do Robolectric). Ele vale só na VM: o repo, o CI e a máquina local não mudam.

## Roteiro (numa sessão cloud)
1. `free -m`: abaixo de ~4 GB disponíveis, pare.
2. Sintaxe: `bash -n scripts/cloud-setup.sh .claude/hooks/session-start.sh && python3 -m json.tool .claude/settings.json >/dev/null` → sem saída.
3. Setup: `tail -1 /tmp/cloud-setup.log` → `[cloud-setup] Pronto. Java <17–21>, Android SDK (platforms;android-34 build-tools;34.0.0), Gradle 8.9.` e `/tmp/cloud-setup.done` existe. Rodando à mão: `bash scripts/cloud-setup.sh && source ~/.cloud-setup/env.sh`.
4. Segunda execução do script: termina com a mesma linha e não baixa nada de novo (idempotente).
5. Build, em segundo plano: `./gradlew :core:test testDebugUnitTest assembleDebug --console=plain` → `BUILD SUCCESSFUL`; `app/build/prints/*.png` e `app/build/outputs/apk/debug/app-debug.apk` existem.
6. Abra um print de `app/build/prints` e confira que é a tela, não uma imagem vazia.

## Casos de borda
- As ferramentas do Android (`commandlinetools`) têm versão e SHA-256 fixos no script: trocou a versão, troque o hash junto (o do arquivo oficial), senão o setup para no download.
- `dl.google.com` fora dos domínios do ambiente: o script para em `ERRO` no download do SDK e o hook mostra `FALHOU`; a sessão serve só para ler e editar.
- 429 do Maven Central mesmo com o espelho (artefato que só existe lá): rode de novo com `--max-workers=2 --no-parallel`; nunca `--refresh-dependencies` (refaz todos os downloads e piora o limite).
- Várias sessões ou agentes na mesma VM: nunca `./gradlew --stop` (derruba o build dos outros).

## Evidência obrigatória
- Últimas linhas do `/tmp/cloud-setup.log` e do build em `.verificacao/<data>-<branch>/` ou no PR.

## Limites
- Emissor IR, vibração, APK no aparelho, aviso de atualização e instalador não se verificam na VM.
- Release, assinatura e publicação ficam só no CI (`apk.yml`, job `release`); nenhum keystore entra na VM.
