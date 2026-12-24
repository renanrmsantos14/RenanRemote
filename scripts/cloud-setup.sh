#!/usr/bin/env bash
# Prepara a VM das sessões cloud do Claude Code (chamado pelo hook .claude/hooks/session-start.sh):
# JDK (o Java 17–21 da imagem; sem ele, Temurin 17 como o CI) e o Android SDK mínimo em ~/.cloud-setup, com JAVA_HOME, ANDROID_HOME
# e PATH no $CLAUDE_ENV_FILE (o shell da sessão não lê ~/.bashrc), e um espelho do Maven Central só
# para a VM. Idempotente; sem segredos.
# Não compila: termina com ./gradlew --version. Nada de keystore, assinatura ou release.
set -euo pipefail
log() { printf '\n[cloud-setup] %s\n' "$*"; }

cd "$(dirname "$0")/.."

BASE="$HOME/.cloud-setup"
JDK_DIR="$BASE/jdk-17"
SDK_DIR="$BASE/android-sdk"
COMPILE_SDK="$(sed -n 's/^ *compileSdk *= *\([0-9]*\).*/\1/p' app/build.gradle.kts)"
[ -n "$COMPILE_SDK" ] || { echo "[cloud-setup] ERRO: compileSdk não encontrado em app/build.gradle.kts." >&2; exit 1; }
# build-tools: o padrão do AGP 8.7 (o app não fixa buildToolsVersion).
SDK_PACKAGES=("platforms;android-$COMPILE_SDK" "build-tools;34.0.0")
CMDLINE_TOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
CMDLINE_TOOLS_SHA256="2d2d50857e4eb553af5a6dc3ad507a17adf43d115264b1afc116f95c92e5e258"

mkdir -p "$BASE"
# Uma execução por vez (hook de startup/resume/clear, ou um setup órfão após o timeout do hook).
if command -v flock >/dev/null; then exec 9>"$BASE/.lock"; flock 9; fi
# Temporário no mesmo disco do destino (mv atômico), apagado ao sair. Com o lock, sobras de uma
# execução morta (SIGKILL no timeout não roda o trap) podem ser apagadas.
rm -rf "$BASE"/tmp.*
TMP="$(mktemp -d "$BASE/tmp.XXXXXX")"
trap 'rm -rf "$TMP"' EXIT

# --retry sozinho não repete queda no meio da transferência nem conexão recusada.
CURL=(curl -fsSL --retry 3 --retry-connrefused)
case "$(curl --help all 2>/dev/null)" in *--retry-all-errors*) CURL+=(--retry-all-errors) ;; esac

case "$(uname -m)" in
  x86_64) ARCH=x64 ;;
  aarch64|arm64) ARCH=aarch64 ;;
  *) echo "[cloud-setup] ERRO: arquitetura $(uname -m) sem suporte." >&2; exit 1 ;;
esac

# ---------- JDK ----------
# O AGP 8.7 e o Gradle 8.9 rodam em Java 17 a 21; o código compila para 17 nos dois casos.
java_major() { "$1/bin/java" -version 2>&1 | sed -n 's/.*version "\([0-9]*\).*/\1/p' | head -1; }
java_ok() { [ -n "$1" ] && [ -x "$1/bin/javac" ] && case "$(java_major "$1")" in 17|18|19|20|21) true ;; *) false ;; esac; }
JAVA_HOME_FOUND=""
for d in "$JDK_DIR" "${JAVA_HOME:-}" /usr/lib/jvm/*17* /usr/lib/jvm/*21*; do
  if java_ok "$d"; then JAVA_HOME_FOUND="$d"; break; fi
done
if [ -z "$JAVA_HOME_FOUND" ]; then
  log "Baixando JDK 17 (Temurin, $ARCH)"
  "${CURL[@]}" -o "$TMP/jdk.tar.gz" \
    "https://api.adoptium.net/v3/binary/latest/17/ga/linux/$ARCH/jdk/hotspot/normal/eclipse"
  mkdir -p "$TMP/jdk"
  tar -xzf "$TMP/jdk.tar.gz" -C "$TMP/jdk"
  rm -rf "$JDK_DIR"
  mv "$TMP/jdk"/jdk-17* "$JDK_DIR"
  JAVA_HOME_FOUND="$JDK_DIR"
fi
export JAVA_HOME="$JAVA_HOME_FOUND"
export PATH="$JAVA_HOME/bin:$PATH"
log "Java: $(java -version 2>&1 | grep -m1 version) em $JAVA_HOME"

# ---------- Android SDK ----------
export ANDROID_HOME="$SDK_DIR"
SDKMANAGER="$SDK_DIR/cmdline-tools/latest/bin/sdkmanager"
if [ ! -x "$SDKMANAGER" ]; then
  log "Baixando Android command-line tools (dl.google.com)"
  "${CURL[@]}" -o "$TMP/tools.zip" "$CMDLINE_TOOLS_URL"
  echo "$CMDLINE_TOOLS_SHA256  $TMP/tools.zip" | sha256sum -c --quiet -
  if command -v unzip >/dev/null; then unzip -q "$TMP/tools.zip" -d "$TMP/tools"
  else
    python3 -c 'import sys,zipfile; zipfile.ZipFile(sys.argv[1]).extractall(sys.argv[2])' "$TMP/tools.zip" "$TMP/tools"
    chmod +x "$TMP/tools/cmdline-tools/bin/"*  # zipfile não preserva permissões
  fi
  mkdir -p "$SDK_DIR/cmdline-tools"
  rm -rf "$SDK_DIR/cmdline-tools/latest"
  mv "$TMP/tools/cmdline-tools" "$SDK_DIR/cmdline-tools/latest"
fi
missing_packages() { for p in "${SDK_PACKAGES[@]}"; do [ -d "$SDK_DIR/${p//;//}" ] || echo "$p"; done; }
mapfile -t MISSING < <(missing_packages)
if [ "${#MISSING[@]}" -gt 0 ]; then
  log "Instalando no SDK: ${MISSING[*]}"
  # Saída do sdkmanager (barras de progresso) fora do log; as últimas linhas entram nele se falhar.
  (yes 2>/dev/null || true) | "$SDKMANAGER" --sdk_root="$SDK_DIR" "${MISSING[@]}" > "$TMP/sdkmanager.log" 2>&1 \
    || { tr '\r' '\n' < "$TMP/sdkmanager.log" | tail -20 >&2; echo "[cloud-setup] ERRO: sdkmanager falhou." >&2; exit 1; }
fi
# O sdkmanager pode sair com 0 sem instalar: confere de novo.
mapfile -t MISSING < <(missing_packages)
[ "${#MISSING[@]}" -eq 0 ] || { echo "[cloud-setup] ERRO: não instalado em $SDK_DIR: ${MISSING[*]}" >&2; exit 1; }
log "Android SDK em $SDK_DIR: ${SDK_PACKAGES[*]}"

# ---------- Espelho do Maven Central (só na VM) ----------
# O Maven Central responde 429 para o IP de saída da VM no meio do download. O espelho oficial no
# Google Cloud entra antes dele, para o Gradle (init script do usuário, fora do repo) e para o
# Robolectric (variável lida em app/build.gradle.kts). CI e máquina local seguem no Maven Central.
MIRROR="https://maven-central.storage-download.googleapis.com/maven2/"
mkdir -p "$HOME/.gradle/init.d"
cat > "$HOME/.gradle/init.d/espelho-maven-central.gradle" <<EOF
// Gerado por scripts/cloud-setup.sh do RenanRemote.
beforeSettings { settings ->
    settings.pluginManagement.repositories { maven { name = "EspelhoMavenCentral"; url = "$MIRROR" } }
    settings.dependencyResolutionManagement.repositories { maven { name = "EspelhoMavenCentral"; url = "$MIRROR" } }
}
EOF
export ROBOLECTRIC_DEPENDENCY_REPO_URL="$MIRROR"

# ---------- Variáveis da sessão (substitui o bloco anterior: resume não duplica) ----------
# Sem CLAUDE_ENV_FILE (rodando à mão), o mesmo bloco vai para ~/.cloud-setup/env.sh: `source` nele.
ENV_FILE="${CLAUDE_ENV_FILE:-$BASE/env.sh}"
touch "$ENV_FILE"
sed -i '/# cloud-setup$/d' "$ENV_FILE"
{
  echo "export JAVA_HOME=\"$JAVA_HOME\"  # cloud-setup"
  echo "export ANDROID_HOME=\"$SDK_DIR\"  # cloud-setup"
  echo "export ROBOLECTRIC_DEPENDENCY_REPO_URL=\"$MIRROR\"  # cloud-setup"
  echo "export PATH=\"$JAVA_HOME/bin:\$PATH\"  # cloud-setup"
} >> "$ENV_FILE"

# ---------- Checagem leve: baixa o Gradle do wrapper sem compilar ----------
# O wrapper não repete download que caiu (timeout de 10 s): até 3 tentativas.
for try in 1 2 3; do
  OUT="$(./gradlew --version 2>&1)" && break
  [ "$try" -lt 3 ] || { echo "$OUT" | grep -v '^\s*at ' >&2; echo "[cloud-setup] ERRO: ./gradlew --version falhou 3 vezes." >&2; exit 1; }
  log "./gradlew --version falhou (tentativa $try); tentando de novo"
done
log "Pronto. Java $(java_major "$JAVA_HOME"), Android SDK (${SDK_PACKAGES[*]}), $(grep -m1 '^Gradle ' <<< "$OUT")."
