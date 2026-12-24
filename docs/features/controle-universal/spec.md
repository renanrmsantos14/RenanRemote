# Spec · Controle universal (fase 1)

- Projeto: [RenanRemote universal](../../projeto.md), módulo 1
- Objetivo: RenanRemote vira controle universal: adicionar aparelho por marca e teste, cada um com tela própria, visual novo.
- Fora do escopo: ar de todas as marcas com estado completo (módulo 2), Wi-Fi (3), cenas, widget e atalho rápido (4), Play Store, aprender tecla.

Visual: direção D do protótipo, mescla de A e B pedida pelo Renan (`prints/prototipo.png`): preto, âmbar e teclas da A; cartões ilustrados por cômodo e assistente da B.

## Cenários de aceite
Uma linha por cenário. O ID nunca muda nem é reaproveitado; cenário que sai vira `retirado`.

| ID | Cenário (ação → resultado) | Estado | Prova |
|---|---|---|---|
| C1 | Atualizar o app já usado → TV Samsung e ar Consul aparecem no Início, com o modelo do ar escolhido antes, e continuam controlando | pendente | — |
| C2 | Abrir o Início → cartões ilustrados por tipo, filtro Todos e por cômodo, liga/desliga direto no cartão | pendente | — |
| C3 | Adicionar → escolher o tipo (TV, som, decodificador ou streaming, projetor, ventilador, luz, ar) → escolher a marca, com busca | pendente | — |
| C4 | Teste → a tecla grande envia o perfil; "Não, próximo" avança o contador (3 de 14); "Sim, funcionou" pede nome e cômodo e salva | pendente | — |
| C5 | Vários perfis com a mesma tecla Ligar → o assistente pede mais uma tecla (ex.: Volume +) para escolher o certo | pendente | — |
| C6 | Marca fora da lista → busca automática percorre os códigos de ligar daquele tipo, do mais comum ao mais raro | pendente | — |
| C7 | No POCO: adicionar a TV Samsung pelo assistente → a TV obedece ao controle | pendente | — |
| C8 | No POCO: adicionar o ar Consul pelo assistente (modelo A ou B sai do teste) → o ar obedece | pendente | — |
| C9 | Controle de TV ou decodificador → teclas do protótipo; tecla que o perfil não tem fica apagada; "mais teclas" lista o resto do perfil | pendente | — |
| C10 | Som, projetor, ventilador e luz → cada tipo abre a sua tela, com as teclas do tipo | pendente | — |
| C11 | Ar de outra marca vindo da base → controle básico com os estados gravados (desligar, frio, calor, seco) | pendente | — |
| C12 | Barra de baixo troca de aparelho sem voltar ao Início; segurar repete em volume, canal e setas | pendente | — |
| C13 | Editar aparelho → renomear, mudar de cômodo, reordenar e excluir (com confirmação) | pendente | — |
| C14 | Sem internet → catálogo e controles funcionam; a tela Sobre credita as bases de códigos | pendente | — |
| C15 | Cada protocolo do catálogo → sinal igual ao de capturas reais, conferido por teste no CI | passou (local) | `:core:test`: 10 dos 14 protocolos contra gravações reais (`core/src/test/resources/capturas`); NEC42, NEC42ext, SIRC15 e SIRC20 não têm gravação na base e foram conferidos só contra os vetores do firmware do Flipper, na VM |
| C16 | Cada toque → tecla acende e apaga devagar, vibra, luz e nome do comando no topo; sem emissor IR, aviso em vermelho | pendente | — |
| C17 | No POCO: adicionar o som e a outra TV ou outro ar do Renan → obedecem (marcas a informar) | pendente | — |

Estados: `pendente` · `em andamento` · `passou` · `passou (local)` · `falhou` · `não provado` · `retirado`.
`passou` só com prova na superfície que ele usa (link do print, vídeo, PR ou saída). Código pronto sem essa prova é `em andamento`.
Tela: print do CI (render do Compose, sem aparelho) vale `passou (local)`; vira `passou` com o app publicado no POCO. C7, C8 e C17 só o Renan prova.

## Dados e schema
- Catálogo: asset gerado por `tools/catalogo/` a partir do Flipper-IRDB (CC0), num commit fixo. Entram TVs, som (soundbar, receiver, caixa), decodificador e streaming, projetor, ventilador, luz LED e ar (estados gravados). A pasta `_Converted_` fica fora (vem do IRDB).
- Aparelhos do usuário: arquivo JSON no armazenamento do app (nome, cômodo, tipo, marca, perfil e as teclas copiadas do catálogo, para não depender dele depois).
- Ar Consul: continua no `ConsulIr` (modelos A e B), oferecido no assistente como marca Consul.
- Preferências antigas (`RemotePrefs`: aparelho e estado do ar) migram uma vez para o arquivo de aparelhos.

## Quem depende do que muda
- `RemotePrefs` → migração (C1).
- `IrSender`, `SamsungIr`, `ConsulIr` e os testes `SamsungIrTest` e `ConsulIrTest` → continuam valendo; o envio passa a aceitar qualquer sinal e portadora (C15).
- `RemoteScreen`, `AcScreen`, `KeyGlyphs`, `MainActivity` → trocados pelas telas novas (C2, C9 a C12).
- Atualização dentro do app (`update/`) e release do `apk.yml` → não mudam; o CI ganha o job de prints.
- PR #5 (redesenho "console escuro") → substituído por este trabalho; fora de escopo fechar sem ok.

## Irreversível
Nada. Cada merge na `main` publica um APK novo (só com ok do Renan); o APK anterior continua nos releases.
