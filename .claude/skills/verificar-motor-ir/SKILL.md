---
name: verificar-motor-ir
description: Verifica o motor de sinais infravermelhos do RenanRemote (IrCode, codificadores dos protocolos, comparação de sinais e o envio pelo emissor). Use ao mexer em core/.../ir ou em app/.../ir/IrSender.kt.
---

# Verificar o motor de sinais

1. `source ~/.cloud-setup/env.sh && ./gradlew :core:test :app:compileDebugKotlin --console=plain`. Os testes comparam
   cada protocolo com gravações de controles de verdade (`core/src/test/resources/capturas/`).
2. Mexeu num codificador ou na comparação: rode também contra as bases inteiras, que ficam fora do repositório.
   - `FLIPPER_IRDB_DIR`: clone do Flipper-IRDB no commit de `tools/catalogo/gerar.py`. Todo código por protocolo
     da base tem que codificar em menos de 2 s.
   - `FLIPPER_IRTEST_DIR`: pasta `applications/debug/unit_tests/resources/unit_tests/infrared` do firmware do
     Flipper Zero. É GPLv3: serve só para rodar os vetores aqui, nada dela entra no repositório.
   - `FLIPPER_IRDB_DIR=... FLIPPER_IRTEST_DIR=... ./gradlew :core:test --rerun --console=plain`: nenhum teste
     pulado além de `BuscaCapturasTest.gerar`, que é ferramenta.
3. Protocolo novo: entra em `IrProtocol`, no `IrEncoder`, com gravação real em `capturas/` e caso em
   `CapturasTest`. `BuscaCapturasTest.gerar` (com `FLIPPER_IRDB_DIR`) acha gravações candidatas na base.
4. `IrSender` não transmite na thread da tela: os sinais entram numa fila de uma thread só (o emissor só volta
   quando o sinal acaba) e saem na ordem dos toques; a repetição da tecla segurada é pulada se ainda há sinal saindo.
   Mudou isso: confira que `press` e `send` nunca são descartados e que nada volta a chamar `transmit` na tela.
5. Casos de borda que já quebraram: bit de alternância do RC5/RC6 (`toggle`), sinal bruto de tamanho ímpar
   (ganha pausa no fim) e o limite de 2 s por transmissão do Android.

Só no aparelho (não verificado na VM): o emissor de verdade. Depois de mudar codificador de um protocolo que
o Renan usa (Samsung32 na TV, o ar Consul), peça o teste no POCO.
