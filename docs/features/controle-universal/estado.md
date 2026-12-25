# Controle universal (fase 1)

- Objetivo: RenanRemote vira controle universal: adicionar aparelho por marca e teste, cada um com tela própria, visual novo.
- Pronto quando: no POCO, com o app publicado, o Renan adiciona a TV Samsung e o ar Consul pelo assistente novo e controla os dois; catálogo por marca com TV, som, decodificador, projetor, ventilador e luz; protocolos testados contra capturas reais; prints das telas novas no PR.
- Fora do escopo: ar-condicionado de todas as marcas (fase 2; o Consul segue funcionando), Wi-Fi da smart TV (fase 3), cenas, widget e atalho rápido (fase 4), Play Store, aprender tecla do controle original (o POCO só emite IR).
- Nível: 2 (várias telas, catálogo novo, não cabe numa sessão)
- Etapa: 7 de 7 Entregar e retro
- Próximo passo: prova no POCO (C7, C8) e do Komeco com o sinal do controle ZH/JT-03 (C17) · com o Renan
- Branch e PR: claude/kind-cerf-ois421 · [#6](https://github.com/renanrmsantos14/RenanRemote/pull/6) (base e telas, mesclado em 24/12/2026, v0.0.19) · [#7](https://github.com/renanrmsantos14/RenanRemote/pull/7) (Komeco pela tabela do SmartIR, v0.0.21) · [#8](https://github.com/renanrmsantos14/RenanRemote/pull/8) (Komeco do ZH/JT-03, v0.0.23) · terceiro código do Komeco em PR próprio
- Protótipo: direção D, mescla de A (preto, âmbar, teclas, barra de troca) e B (cartões ilustrados por cômodo, assistente com a pergunta) · `prints/prototipo.png`
- Go: 24/12/2026 19:11 por Renan (clique no card do Go)
- PROD: não se aplica (merge na main publica o APK; só com ok do Renan)
- Atualizado: 25/12/2026 03:50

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
| 24/12/2026 | Um PR só (#6): as telas entraram no PR da base, que ainda estava aberto | Regra de um PR por tema; o merge publica tudo de uma vez | Claude |
| 24/12/2026 | Migração vale para quem tem preferência gravada ou atualizou por cima | O app antigo só gravava ao trocar de aparelho ou mexer no ar: quem só usava a TV abriria o Início vazio | Claude |
| 24/12/2026 | Aparelho sem estado conhecido aparece sempre aceso; só o ar Consul mostra ligado e temperatura | Infravermelho é mão única | Claude |
| 24/12/2026 | Ar Consul modelo A ganhou "O ar está ligado?" no controle, e o assistente pede o ar desligado | O liga/desliga do A só inverte: o app pode ficar ao contrário do ar (achado da revisão) | Claude |
| 24/12/2026 | Cartão de aparelho com ligar e desligar separados alterna a cada toque, começando por ligar | Sem isso a maioria das luzes ficava sem liga/desliga no Início | Claude |
| 24/12/2026 | Envio do infravermelho e gravação dos aparelhos fora da thread da tela, em fila | Sinal longo (até 2 s) parava a tela | Claude |
| 24/12/2026 | Segurança: revisado, 3 achados baixos. Corrigidos: link do protótipo fora do repositório público; hash conferido no download das ferramentas do Android. Aceito: o JDK de reserva do preparo da VM segue sem hash | Passo de segurança do PR. O JDK de reserva só é baixado se a imagem vier sem Java, numa VM descartável e sem segredo, e a versão "mais recente" não tem hash fixo | Claude |
| 24/12/2026 | Nomes de aparelhos e cômodos entram no backup do Android da conta de quem usa | Dado pouco sensível, e o backup traz os aparelhos ao trocar de celular; `allowBackup` já era ligado | Claude |
| 24/12/2026 | Ar Komeco entra no catálogo pela tabela do SmartIR (MIT), com desligar, frio e calor grau a grau, seco, ventilar e auto | O Flipper-IRDB não tem Komeco, que é o outro ar do Renan (C17). O sinal é o do protocolo do Midea, igual a uma gravação que a base já tinha de outra marca. Velocidade do ventilador fica para a fase 2 | Claude |
| 25/12/2026 | O Komeco ganha um perfil montado pela regra do sinal do controle ZH/JT-03 (família Chigo), testado antes do perfil do SmartIR | No POCO, o perfil do SmartIR (sinal do Midea) não comandou o Komeco Maxime do Renan: o controle dele é o ZH/JT-03. A base só tem esse sinal gravado até 24 no frio. Lição: marca nova não se publica sem saber o modelo do controle | Claude |
| 25/12/2026 | A marca do aparelho oferece todos os sinais da fábrica: o Komeco testa o ZH/JT-03, o outro controle Chigo e o do SmartIR, nessa ordem | O Renan não quer adivinhar a marca da fábrica: escolhe a marca escrita no aparelho e o assistente tem de ter as possibilidades. A ordem de teste deixou de depender do nome do modelo | Renan |

## Tarefas e provas
| # | Tarefa | Depende de | Cenários (IDs da spec) | Feita |
|---|---|---|---|---|
| 1 | Motor de sinais: `IrSignal`, codificadores dos protocolos do catálogo, envio em qualquer portadora. Prova: testes contra capturas reais no CI | — | C15 | sim · PR 1 |
| 2 | Catálogo: gerador a partir do Flipper-IRDB, asset, leitor, nomes de tecla normalizados, candidatos do assistente (desempate e busca automática). Prova: testes no CI e contagem por tipo | 1 | C14, C5, C6 | sim · PR 1 (lógica dos candidatos; a tela do assistente é a tarefa 6) |
| 3 | Base visual e prints no CI: tema, teclas, ilustrações por tipo, job de prints, `DESIGN.md`, `CLAUDE.md` com "Ambiente cloud" (tela: emil-design-eng). Prova: prints das telas atuais (antes) e dos componentes | — | C16 | sim · PR 1 |
| 4 | Aparelhos salvos, migração e Início (tela: emil-design-eng). Prova: teste da migração e print do Início | 3 | C1, C2 | sim · #6 |
| 5 | Controles por tipo e barra de troca (tela: emil-design-eng). Prova: print de cada tipo | 1, 2, 4 | C9, C10, C11, C12 | sim · #6 |
| 6 | Assistente de adicionar aparelho (tela: emil-design-eng). Prova: teste do fluxo e prints dos 3 passos | 2, 5 | C3, C4, C5, C6 | sim · #6 |
| 7 | Editar aparelho e Sobre (tela: emil-design-eng). Prova: prints | 4 | C13, C14 | sim · #6 |
| 8 | Prova no POCO, pelo Renan, com o app publicado | 1 a 7 | C7, C8, C17 | |

## Pendências e fora de escopo
- Marca do som e da outra TV ou outro ar: perguntar ao montar a prova no POCO.
- Gravação bruta do catálogo com a tecla segurada (abaixo de 2 s) é enviada inteira, com as repetições: um toque pode valer mais de um passo de volume ou brilho nesses perfis. Avaliar aparar as repetições depois do teste no POCO.
- Fechar o #5 (as telas dele foram substituídas pelas do #6): só com ok do Renan.
- Tecla que repete dispara ao encostar. Em celular baixo ou com fonte grande a tela do controle rola, e começar a rolagem em cima de volume, canal, setas ou brilho manda o comando. No POCO não rola. Avaliar depois do teste.
- O assistente recomeça do tipo se a tela for recriada no meio (troca de fonte ou tema do sistema, ou o Android fechar o app). A tela é travada em retrato.
- Busca automática ("Minha marca não está aqui") calcula a ordem dos códigos na thread da tela: dezenas de ms na VM, algumas vezes mais no celular, uma vez por toque. Medir no POCO.
- Na busca automática do ar o Consul não entra (ele tem marca própria, no topo da lista).
- Quem instalar a versão nova e só abrir depois de outra atualização recebe "TV Samsung" e "Ar Consul" sem nunca ter usado (dá para excluir).
- Os testes de print gravam a imagem e não comparam com uma referência: corte de texto só é pego por quem abre o print.
- Publicação: o job `test` na `main` roda bibliotecas de teste de terceiros e pode gravar o cache do Gradle que o job `release` (com a chave de assinatura) reaproveita. Suspeita não confirmada do passo de segurança; a trava seria desligar o cache no `release`. Decisão do Renan, porque mexe na publicação.
- `AppTest` confere "1.423 controles · commit 677dcea" na tela Sobre: regenerar o catálogo exige atualizar o teste.

## Retro
- Três frentes em paralelo, cada uma sem ver o código das outras, repetiram campo de texto, escolha de cômodo, topo e apoio de teste, e deixaram testes presos às telas provisórias. Custou uma rodada de simplificação. Da próxima vez o contrato comum já traz essas peças.
- O defeito mais sério (ar Consul modelo A ao contrário do aparelho, com as teclas travadas) veio de uma regra nova que a tela antiga não tinha, e a spec não tinha cenário para "o app acha uma coisa e o aparelho está em outra". Só a revisão pegou.
- Nos subagentes, as skills de simplificação abriram num contexto sem o diff e não revisaram nada; a passada só valeu porque foi refeita na integração, com o checklist escrito no brief.
- A primeira correção do limite de 2 s por transmissão cortava a gravação no lugar errado; a segunda passada pegou antes do PR.
- O PR da base ficou aberto e as telas entraram nele: um PR grande em vez de dois. O teste do motor novo no POCO, que era o motivo de separar, não aconteceu antes das telas.
