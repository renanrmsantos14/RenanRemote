# Design do RenanRemote

Direção "console escuro", escolhida em 21/12/2026 entre três protótipos.

- **Cores:** fundo preto puro (economiza OLED), teclas `#1A1A1C`, texto `#F2F2F7`, texto secundário `#8A8A8E`.
  Âmbar `#FFB020` só no que está ativo ou é a ação principal (OK, opção escolhida, arco da temperatura, luz de envio).
  Vermelho `#FF4D5A` só no liga/desliga e em erro.
- **Forma:** teclas com canto de 18 dp e 52 dp de altura; teclas redondas de 60 dp; liga/desliga de 76 dp.
- **Estrutura:** `RemoteShell` é a moldura das duas telas: nome do aparelho e luz de envio no topo,
  controle no meio, troca TV/Ar embaixo (alcance do polegar). O que é pouco usado fica recolhido
  (teclado numérico atrás do "123", modelo do ar num diálogo).
- **Retorno ao toque:** a tecla encolhe e acende na hora e apaga devagar; vibra; a luz do topo pisca
  e mostra o nome do último comando. Sem emissor IR, a luz e o texto ficam vermelhos.
- **Movimento:** mola curta no toque, 150–300 ms nas trocas; nada entra com atraso escalonado.
- **Segurar repete** só onde o controle original repete (volume, canal, setas). O ar não repete:
  cada quadro dele leva mais de 200 ms.
- **Texto:** rótulo curto que nomeia o dado; símbolo sem legenda quando o símbolo é universal,
  com o nome no leitor de tela.
