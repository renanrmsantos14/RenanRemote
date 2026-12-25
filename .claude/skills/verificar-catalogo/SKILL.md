---
name: verificar-catalogo
description: Verifica o catálogo de controles do RenanRemote (gerador a partir do Flipper-IRDB, arquivos em assets/catalogo, leitor e candidatos do assistente). Use ao mexer em tools/catalogo, em app/src/main/assets/catalogo ou em core/.../catalog.
---

# Verificar o catálogo

1. Gerar de novo e conferir que nada muda: `python3 -I tools/catalogo/gerar.py --fonte <clone do Flipper-IRDB>`
   e `git status --short app/src/main/assets/catalogo` vazio. Mudou de propósito (tabela de nomes, regra do
   gerador): leia o resumo que o gerador imprime (perfis, marcas, % de teclas com id, descartes por motivo) e
   compare com o `indice.txt` anterior.
2. `source ~/.cloud-setup/env.sh && ./gradlew :core:test --rerun --console=plain`. O `--rerun` é obrigatório
   depois de gerar: o Gradle não vê o asset como entrada do teste. Os testes leem o asset de verdade: código
   e id válidos, contagens iguais às do índice, todo sinal dentro dos 2 s que o Android transmite.
3. Mexeu em `nomes.json`: `--sem-id 20` mostra os nomes mais comuns ainda sem id; id novo entra no enum `Key`.
4. Mexeu nos candidatos (`Candidates.kt`): na TV Samsung o primeiro código a testar continua
   `P Samsung32 7 2` (o da TV do Renan) e a marca tem no máximo 6 códigos de ligar (`CandidatesTest`).
5. Marca que a base não tem entra por `tools/catalogo/extras/smartir/` (tabela de ar do SmartIR, copiada sem mudança
   do commit do README do gerador). Ao acrescentar uma: o teste do catálogo confere as teclas do perfil e, se o
   protocolo já existe gravado em outra marca, compara o sinal com essa gravação (como o Komeco com o Timberk).
   A licença MIT vai junto: `extras/smartir/LICENSE` e a tela Sobre.
6. Perfil montado pela regra do sinal (hoje só o do controle ZH/JT-03, do Komeco): o teste do catálogo compara
   com uma gravação de controle de verdade (`ACs/Chigo/Chigo_KRF-51G_79F.ir`). Mexeu nos tempos ou nos bytes:
   as 20 teclas em comum têm de continuar iguais. O `AddDeviceStateTest` confere que o assistente testa esse
   perfil antes dos outros do Komeco.
   Marca que vende aparelho de outra fábrica: `ALSO_SOLD_AS` repete o perfil nela e `TESTED_FIRST` fixa quem
   é testado primeiro. O teste do catálogo confere a ordem dos perfis do Komeco e que a cópia é igual à original.
7. O arquivo gerado nunca se edita à mão. Trocar o commit da fonte muda o `COMMIT` do `gerar.py` no mesmo PR.

Não verificado na VM: se o código do catálogo comanda o aparelho físico. Isso só o teste do assistente no
POCO responde.
