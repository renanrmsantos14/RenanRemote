# Controle universal (fase 1)

- Objetivo: RenanRemote vira controle universal: adicionar aparelho por marca e teste, cada um com tela própria, visual novo.
- Pronto quando: no POCO, com o app publicado, o Renan adiciona a TV Samsung e o ar Consul pelo assistente novo e controla os dois; catálogo por marca com TV, som, decodificador, projetor, ventilador e luz; protocolos testados contra capturas reais; prints das telas novas no PR.
- Fora do escopo: ar-condicionado de todas as marcas (fase 2; o Consul segue funcionando), Wi-Fi da smart TV (fase 3), cenas, widget e atalho rápido (fase 4), Play Store, aprender tecla do controle original (o POCO só emite IR).
- Nível: 2 (várias telas, catálogo novo, não cabe numa sessão)
- Etapa: 5 de 7 Construir
- Próximo passo: tarefas 4 a 7 (telas) sobre a base do PR 1 · sozinho; merge do PR 1 · com o Renan
- Branch e PR: claude/kind-cerf-ois421 · ainda não
- Protótipo: direção D, mescla de A (preto, âmbar, teclas, barra de troca) e B (cartões ilustrados por cômodo, assistente com a pergunta) · `prints/prototipo.png` · canvas https://claude.ai/artifact/T5X92nAkqit8mCxHWKt6tQ
- Go: 24/12/2026 19:11 por Renan (clique no card do Go)
- PROD: não se aplica (merge na main publica o APK; só com ok do Renan)
- Atualizado: 24/12/2026 19:11

## Decisões
| Data | Decisão | Por quê | Quem decidiu |
|---|---|---|---|
| 24/12/2026 | Contrato da fase 1 confirmado (card) | Pedido: app muito mais completo e bonito, com quase todos os aparelhos | Renan |
| 24/12/2026 | Público: Renan e família, instalação pelo GitHub como hoje | Libera usar as bases abertas com crédito na tela Sobre | Renan |
| 24/12/2026 | Aparelhos para prova no POCO: TV Samsung, ar Consul, som/soundbar/rádio e outra TV ou outro ar (marcas a informar) | São os que ele tem em casa | Renan |
| 24/12/2026 | Não refazer do zero: mantém envio IR, atualização e CI; troca motor, catálogo e telas | App tem 2.400 linhas e o envio IR está certo | Claude |
| 24/12/2026 | Fontes de códigos: Flipper-IRDB (CC0) para TV, som, projetor, ventilador e luz; ar fica para a fase 2 (IRremoteESP8266 LGPL, SmartIR MIT) | Licença livre e cobertura medida: 9.001 controles, TVs de 122 marcas | Claude |
| 24/12/2026 | IRDB (probonopd) fica fora por enquanto | Licença exige avisar o projeto por issue e ceder cópias; só com ok do Renan | Claude |
| 24/12/2026 | Assistente segue o fluxo do Mi Remote: tipo → marca → tecla grande → "respondeu?" sim/não, um perfil por vez | Foi o que ele descreveu como referência | Renan |
| 24/12/2026 | Visual: "pode mesclar a e b" entre A Console, B Casa e C Objeto (recomendada: C) | Gosto dele | Renan |
| 24/12/2026 | Na mescla, a pele é a da A (escura) e a estrutura é a da B; ilustração tem cor própria (ar ciano, TV colorida), a interface só âmbar e vermelho | Uso à noite e coerência das teclas | Claude |
| 24/12/2026 | Ar de outras marcas entra na fase 1 só como controle básico (estados gravados da base) | Sai de graça do mesmo motor; o completo é o módulo 2 | Claude |
| 24/12/2026 | PRs em sequência na branch claude/kind-cerf-ois421: motor e catálogo; base visual e Início; controles; assistente e edição | A sessão só publica nessa branch; cada merge vira versão no POCO | Claude |
| 24/12/2026 | O #5 (redesenho "console escuro") fica parado; a direção dele é uma das opções do protótipo | Este trabalho refaz as mesmas telas | Claude |
| 24/12/2026 | Lógica pura (protocolos, catálogo, candidatos) num módulo `core` sem Android; SamsungIr e ConsulIr mudaram para lá | Testa em segundos, sem emulador, e as telas não se misturam com os protocolos | Claude |
| 24/12/2026 | `dl.google.com` liberado no ambiente Padrão; a VM passa a compilar, testar e tirar os prints | Sem isso cada volta ia ao CI | Renan (aprovação no card do ambiente) |
| 24/12/2026 | Na VM, Gradle e Robolectric usam o espelho do Maven Central no Google Cloud | O Maven Central responde 429 para o IP de saída da VM | Claude |
| 24/12/2026 | Capturas reais de teste vêm do Flipper-IRDB (CC0); o firmware do Flipper (GPLv3) serve só de referência de fatos e de vetores rodados na VM, sem copiar nada para o repo | Repositório público: nada de código ou arquivo GPL dentro dele | Claude |
| 24/12/2026 | 2 PRs em vez de 4: (1) base, motor e catálogo, sem mudar tela; (2) todas as telas novas de uma vez | Cada merge publica no POCO: tela pela metade não pode chegar à família; o PR 1 prova no aparelho que nada quebrou | Claude |

## Tarefas e provas
| # | Tarefa | Depende de | Cenários (IDs da spec) | Feita |
|---|---|---|---|---|
| 1 | Motor de sinais: `IrSignal`, codificadores dos protocolos do catálogo, envio em qualquer portadora. Prova: testes contra capturas reais no CI | — | C15 | sim · PR 1 |
| 2 | Catálogo: gerador a partir do Flipper-IRDB, asset, leitor, nomes de tecla normalizados, candidatos do assistente (desempate e busca automática). Prova: testes no CI e contagem por tipo | 1 | C14, C5, C6 | sim · PR 1 (lógica dos candidatos; a tela do assistente é a tarefa 6) |
| 3 | Base visual e prints no CI: tema, teclas, ilustrações por tipo, job de prints, `DESIGN.md`, `CLAUDE.md` com "Ambiente cloud" (tela: emil-design-eng). Prova: prints das telas atuais (antes) e dos componentes | — | C16 | sim · PR 1 |
| 4 | Aparelhos salvos, migração e Início (tela: emil-design-eng). Prova: teste da migração e print do Início | 3 | C1, C2 | |
| 5 | Controles por tipo e barra de troca (tela: emil-design-eng). Prova: print de cada tipo | 1, 2, 4 | C9, C10, C11, C12 | |
| 6 | Assistente de adicionar aparelho (tela: emil-design-eng). Prova: teste do fluxo e prints dos 3 passos | 2, 5 | C3, C4, C5, C6 | |
| 7 | Editar aparelho e Sobre (tela: emil-design-eng). Prova: prints | 4 | C13, C14 | |
| 8 | Prova no POCO, pelo Renan, com o app publicado | 1 a 7 | C7, C8, C17 | |

## Pendências e fora de escopo
- Marca do som e da outra TV ou outro ar: perguntar ao montar a prova no POCO.
- Gravação bruta do catálogo com a tecla segurada (abaixo de 2 s) é enviada inteira, com as repetições: um toque pode valer mais de um passo de volume ou brilho nesses perfis. Avaliar aparar as repetições depois do teste no POCO.
- Assistente (tarefa 6): quando a tecla de teste é "ligar" sem "desligar" (luz, alguns ares), pedir o aparelho desligado antes do teste; ligado, nada muda e o perfil certo leva um "não".
- Fechar o #5 quando o primeiro PR de tela desta feature abrir, com ok do Renan.

## Retro
-
