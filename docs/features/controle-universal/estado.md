# Controle universal (fase 1)

- Objetivo: RenanRemote vira controle universal: adicionar aparelho por marca e teste, cada um com tela própria, visual novo.
- Pronto quando: no POCO, com o app publicado, o Renan adiciona a TV Samsung e o ar Consul pelo assistente novo e controla os dois; catálogo por marca com TV, som, decodificador, projetor, ventilador e luz; protocolos testados contra capturas reais; prints das telas novas no PR.
- Fora do escopo: ar-condicionado de todas as marcas (fase 2; o Consul segue funcionando), Wi-Fi da smart TV (fase 3), cenas, widget e atalho rápido (fase 4), Play Store, aprender tecla do controle original (o POCO só emite IR).
- Nível: 2 (várias telas, catálogo novo, não cabe numa sessão)
- Etapa: 2 de 7 Protótipo
- Próximo passo: 3 direções visuais lado a lado e card "Isso resolve?" · com você
- Branch e PR: claude/kind-cerf-ois421 · ainda não
- Protótipo: pendente
- Go: pendente
- PROD: não se aplica (merge na main publica o APK; só com ok do Renan)
- Atualizado: 24/12/2026 18:47

## Decisões
| Data | Decisão | Por quê | Quem decidiu |
|---|---|---|---|
| 24/12/2026 | Contrato da fase 1 confirmado (card) | Pedido: app muito mais completo e bonito, com quase todos os aparelhos | Renan |
| 24/12/2026 | Público: Renan e família, instalação pelo GitHub como hoje | Libera usar as bases abertas com crédito na tela Sobre | Renan |
| 24/12/2026 | Aparelhos para prova no POCO: TV Samsung, ar Consul, som/soundbar/rádio e outra TV ou outro ar (marcas a informar) | São os que ele tem em casa | Renan |
| 24/12/2026 | Não refazer do zero: mantém envio IR, atualização e CI; troca motor, catálogo e telas | App tem 2.400 linhas e o envio IR está certo | Claude |
| 24/12/2026 | Fontes de códigos: Flipper-IRDB (CC0) para TV, som, projetor, ventilador e luz; ar fica para a fase 2 (IRremoteESP8266 LGPL, SmartIR MIT) | Licença livre e cobertura medida: 9.001 controles, TVs de 122 marcas | Claude |
| 24/12/2026 | IRDB (probonopd) fica fora por enquanto | Licença exige avisar o projeto por issue e ceder cópias; só com ok do Renan | Claude |
| 24/12/2026 | O #5 (redesenho "console escuro") fica parado; a direção dele é uma das opções do protótipo | Este trabalho refaz as mesmas telas | Claude |

## Tarefas e provas
| # | Tarefa | Depende de | Cenários (IDs da spec) | Modelo | Feita |
|---|---|---|---|---|---|

## Pendências e fora de escopo
- Marca do som e da outra TV ou outro ar: perguntar ao montar a prova no POCO.
- Repositório sem "Ambiente cloud" (CLAUDE.md e hook): entra no primeiro PR; a skill `preparar-nuvem` não existe nesta VM.
- Fechar o #5 quando o primeiro PR de tela desta feature abrir, com ok do Renan.

## Retro
-
