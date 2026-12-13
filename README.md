# RenanRemote

Controle remoto da TV Samsung (75″) usando o emissor infravermelho do celular (POCO X5 Pro 5G).

- Protocolo Samsung32 a 38 kHz, endereço 0x07 (códigos em `app/src/main/java/br/renan/renanremote/ir/SamsungIr.kt`).
- Atualização dentro do app: consulta o último release do GitHub, baixa o APK, confere o SHA-256 e abre o instalador.
- Build e APK: GitHub Actions (`.github/workflows/apk.yml`). Cada push na `main` publica um release `v0.0.<run>`.
- Secrets do repositório: `KEYSTORE_BASE64` e `KEYSTORE_PASSWORD` (keystore PKCS12 de release, alias `renanremote`).

Limitação conhecida: o protocolo varia por modelo de TV; se alguma tecla não responder, o código dela deve ser ajustado no `SamsungKey`.
