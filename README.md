# RenanRemote

Controle remoto universal para Android: usa o emissor infravermelho do celular (feito no POCO X5 Pro 5G) para comandar TV, som, decodificador ou streaming, projetor, ventilador, luz e ar-condicionado.

## Como funciona
- **Adicionar aparelho:** escolha o tipo e a marca, aponte o celular e toque a tecla grande. O app pergunta se o aparelho reagiu e tenta um código por vez até acertar; "Minha marca não está aqui" testa os códigos de todas as marcas.
- **Início:** os aparelhos salvos em cartões, por cômodo, com liga/desliga direto no cartão.
- **Controle:** cada tipo tem a sua tela. Tecla que o controle original não tem fica apagada, e "mais teclas" mostra o resto.
- **Ar Consul:** controle completo (temperatura, modo e ventilação) nos dois modelos do app. Ar de outras marcas tem o controle básico da base de códigos.
- **Atualização dentro do app:** consulta o último release do GitHub, baixa o APK, confere o SHA-256 e abre o instalador.

O infravermelho é de mão única: o app não sabe se a TV está ligada. Só o ar Consul guarda estado, porque cada comando dele leva o estado inteiro.

## Códigos
- Catálogo de 1.423 controles gerado por `tools/catalogo/` e gravado em `app/src/main/assets/catalogo/`: 1.420 do [Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB) (CC0) e três do ar Komeco, um montado pela regra do sinal do controle ZH/JT-03, um repetido da marca Chigo (mesma fábrica) e um do [SmartIR](https://github.com/smartHomeHub/SmartIR) (MIT).
- 14 formatos de sinal (NEC, Samsung32, RC5, RC6, Sony SIRC, Kaseikyo, RCA, Pioneer e variações) mais gravações brutas, em `core/`. Os codificadores são conferidos contra gravações de controles de verdade.
- Ar Consul em `core/src/main/kotlin/br/renan/renanremote/ir/ConsulIr.kt`: modelo A (Bem Estar CBV/CBY, protocolo Whirlpool de 21 bytes) e modelo B (Consul mais antigo, 7 bytes repetidos 3 vezes), conferidos contra capturas dos controles originais.
- Fonte da interface: Geist (licença OFL).

## Projeto
- `core/`: lógica pura, sem Android (sinais, catálogo, candidatos do assistente).
- `app/`: telas em Jetpack Compose, envio pelo emissor, aparelhos salvos e atualização.
- Visual: `DESIGN.md`. Instruções para agentes: `CLAUDE.md`.
- Testes: `./gradlew :core:test testDebugUnitTest assembleDebug`. Os prints das telas saem em `app/build/prints`.
- Build e APK: GitHub Actions (`.github/workflows/apk.yml`). Cada push na `main` publica um release `v0.0.<run>`.
- Secrets do repositório: `KEYSTORE_BASE64` e `KEYSTORE_PASSWORD` (keystore PKCS12 de release, alias `renanremote`).

Limite conhecido: o celular só emite infravermelho, não recebe. Não dá para aprender a tecla de um controle original.
