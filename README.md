# RenanRemote

Controle remoto da TV Samsung (75″) e do ar-condicionado split Consul usando o emissor infravermelho do celular (POCO X5 Pro 5G). O cabeçalho do app troca entre os dois.

- Protocolo Samsung32 a 38 kHz, endereço 0x07 (códigos em `app/src/main/java/br/renan/renanremote/ir/SamsungIr.kt`).
- Ar Consul a 38 kHz, dois protocolos escolhidos na tela (`ir/ConsulIr.kt`): modelo A (Bem Estar CBV/CBY, protocolo Whirlpool de 21 bytes, liga/desliga na mesma tecla) e modelo B (Consul mais antigo, 7 bytes repetidos 3 vezes). Os quadros são conferidos em `ConsulIrTest` contra capturas de controles originais (base SmartIR, códigos 1241 e 1240).
- Atualização dentro do app: consulta o último release do GitHub, baixa o APK, confere o SHA-256 e abre o instalador.
- Build e APK: GitHub Actions (`.github/workflows/apk.yml`). Cada push na `main` publica um release `v0.0.<run>`.
- Secrets do repositório: `KEYSTORE_BASE64` e `KEYSTORE_PASSWORD` (keystore PKCS12 de release, alias `renanremote`).

Limitação conhecida: o protocolo varia por modelo de TV; se alguma tecla não responder, o código dela deve ser ajustado no `SamsungKey`.
