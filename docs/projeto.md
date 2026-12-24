# Projeto · RenanRemote universal

- Objetivo: controlar qualquer aparelho da casa (TV, ar, som, decodificador, projetor, ventilador, luz) pelo celular, adicionando por marca e teste, com visual lapidado.
- Fora do escopo: Play Store; aprender tecla do controle original (o POCO só emite IR).
- Atualizado: 24/12/2026 19:15

## Módulos
Um módulo = uma feature com a sua `spec.md`. A cobertura não se escreve aqui: é contada nas tabelas de cenários das specs.

| # | Módulo | Spec | Depende de |
|---|---|---|---|
| 1 | Controle universal: catálogo, assistente de adicionar e telas novas | [spec](features/controle-universal/spec.md) | — |
| 2 | Ar-condicionado de todas as marcas, com estado completo | ainda não | 1 |
| 3 | Smart TV por Wi-Fi (teclado, abrir apps, sem apontar) | ainda não | 1 |
| 4 | Cenas, widget e atalho rápido | ainda não | 1 |

## Requisitos do projeto sem módulo ainda
- Marcas que as bases abertas não cobrem (ex.: Semp, Multilaser, Britânia): hoje caem na busca automática do módulo 1.
- Base IRDB (probonopd): mais 649 marcas, mas a licença pede avisar o projeto por issue e dar crédito; só com ok do Renan.
