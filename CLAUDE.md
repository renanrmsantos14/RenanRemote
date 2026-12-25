# RenanRemote

Controle remoto universal por infravermelho para Android (Kotlin, Jetpack Compose). Repositório público: nenhum segredo entra. Visual: `DESIGN.md`. Feature em andamento: `docs/features/`.

Merge na `main` publica um APK novo (`.github/workflows/apk.yml`, job `release`) que o app instalado oferece como atualização: só com o ok do Renan.

## Onde mexer
- `core/`: lógica pura, sem Android (protocolos IR, catálogo, candidatos do assistente). Testa em JVM comum: `./gradlew :core:test`.
- `app/`: telas (Compose), envio pelo emissor IR do aparelho (`ir/IrSender.kt`), aparelhos salvos e atualização dentro do app (`update/`).
- `app/src/main/assets/catalogo/` é gerado por `tools/catalogo/` a partir do Flipper-IRDB e das tabelas de `tools/catalogo/extras/` (marcas que a base não tem): mudança feita à mão se perde.

## Testes
- `./gradlew :core:test testDebugUnitTest assembleDebug` (o mesmo do CI, em todo PR).
- Prints das telas: os testes `*ScreenshotTest` (Roborazzi, sem aparelho) gravam em `app/build/prints`; o CI publica a pasta como artefato `prints`.
- Emissor IR de verdade só no aparelho: o que depende dele é "não verificado" até o Renan testar no POCO.

## Ambiente cloud
- Ambiente "Padrão" de claude.ai/code, sem variável nem segredo; precisa de `dl.google.com` nos domínios liberados (Android SDK). O hook SessionStart (`.claude/hooks/session-start.sh`) roda `scripts/cloud-setup.sh` só na nuvem; log em `/tmp/cloud-setup.log`, pronto quando existe `/tmp/cloud-setup.done`. Se falhar, a sessão segue e mostra `[cloud-setup] FALHOU`.
- O setup usa o Java 17–21 da imagem (sem ele, baixa o Temurin 17), instala em `~/.cloud-setup` o Android SDK mínimo (`platforms;android-34`, `build-tools;34.0.0`, ~440 MB), aponta o Gradle e o Robolectric para o espelho do Maven Central no Google Cloud (o Maven Central responde 429 para a VM) e baixa o Gradle do wrapper. Não compila nada.
- Roda na VM (provado em 24/12/2026): `./gradlew :core:test testDebugUnitTest assembleDebug` e os prints das telas. Rodando o setup à mão: `source ~/.cloud-setup/env.sh` antes do Gradle.
- Com mais de um agente na VM, nunca `./gradlew --stop`. Roteiro: skill `verificar-ambiente-cloud`.
- Não se verifica na VM: emissor IR, vibração, o APK no aparelho, o aviso de atualização e o instalador.
- Proibido na nuvem: `assembleRelease` assinado, keystore ou secret `KEYSTORE_*`, tag, release, publicar APK e push na `main`. Não crie nem commite `local.properties`: o SDK vem por `ANDROID_HOME`.
