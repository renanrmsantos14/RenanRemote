# Design do RenanRemote

Direção D: preto, âmbar e teclas de console, com cartões ilustrados por cômodo. Protótipo em
`docs/features/controle-universal/prints/prototipo.png`. Peças em `ui/theme` e `ui/kit`; galeria nos prints
`app/build/prints/kit-*.png`. Toda tela nova fica dentro de `RenanRemoteTheme` e usa essas peças.

## Cores (`RemotePalette`)
| Papel | Valor |
|---|---|
| Fundo | `#000000` |
| Tecla / tecla clara / sobre ilustração | `#17171A` / `#232327` / `#26262B` |
| Cartão / borda | `#141416` / `#232327` |
| Texto / secundário / em tecla com legenda | `#F2F2F7` / `#9A9AA0` / `#C9C9CF` |
| Âmbar / texto sobre âmbar | `#FFB020` / `#1A1200` |
| Vermelho | `#FF4D5A` |

- **Âmbar** só no ativo e na ação principal: OK, opção escolhida, "Sim, funcionou", aba atual, luz de envio.
- **Vermelho** só no liga/desliga e em erro.
- **Ilustrações têm cor própria** (`ArtPalette.kt`); essas cores não vão para teclas nem textos.

## Tipografia (`RemoteType`)
Geist no texto; Geist Mono nos rótulos em maiúsculas espaçadas (11 sp) e nas leituras ("23 °C", "03 / 14").
Texto de uma linha em tecla encolhe até 80% antes de cortar (`KeyText`). Rótulo curto que nomeia o dado;
ícone universal sem legenda, com o nome no leitor de tela. Sem subtítulo que repete o título.

## Forma
Tecla com canto de 18 dp e 54 dp de altura; redonda de 60; liga/desliga de 78; assistente de 148; direcional
de 248 com OK de 100. Cartão com canto 28 e borda interna de 1 dp. Margem de tela 20 dp; entre teclas, 10 dp
(8 nos chips); alvo de toque de pelo menos 48 dp.

## Teclas
- `IconKey`, `LabelKey`, `CaptionKey`, `CircleKey`, `PowerKey`, `HeroKey`, `Rocker`, `DPad`, `ChoiceChip`.
  Tecla nova parte de `RemoteKey`, que já traz brilho, escala, vibração e alvo mínimo.
- Tecla que o controle não tem: `enabled = false` (apagada, sem resposta). Não esconder: o desenho do
  controle não muda de um perfil para outro.
- Segurar repete (400 ms, depois a cada 110 ms) só em volume, canal, setas, brilho e trapézio; o ar
  não repete. O toque chama `onClick` e cada repetição chama `onRepeat` (o emissor manda outro quadro
  na tecla segurada). Tecla que repete dispara ao encostar: não a coloque em área que rola.
- Controles (`ui/remote`): o miolo só rola quando a tela não comporta. O nome no topo abre a edição
  (lápis na segunda linha). Em folha, as teclas usam o tom `Raised`, senão somem no fundo do cartão.
- `KeyFace`, `DPadFace`, `RockerFace`, `ChoiceChipFace` e `DeviceHeaderFace` são só desenho, para prints.

## Movimento (`RemoteMotion`)
Toque: escala 0,95 e fundo `#4A3810` na hora; o brilho apaga em 0,6 s; curva `cubic-bezier(.23,1,.32,1)`.
Cartão afunda para 0,975. Luz de envio acende e apaga em 1,4 s. Só se mexe sozinho o que representa algo
ligado: ar, ondas do som, ventilador, ondas e anéis do assistente. Com as animações do sistema desligadas,
tudo fica na pose parada.

## Ilustrações (`DeviceArt`)
Sete tipos (`DeviceType`, do `core`), formas chapadas, cantos redondos, sem contorno preto nem sombra difusa.
`Scene` preenche o espaço (vira sala a partir de 260 × 200 dp, senão a composição enxuta); `Thumb` é o
quadrado. `on = false` desenha desligado. No Início, `animate = false` (o padrão do `DeviceCard`): vários
cartões repintando sem parar gastam bateria.

## Ícone do app
O direcional com o OK âmbar sobre preto (`ic_launcher_tile`, `ic_launcher_foreground`): disco `#26262B` com
borda `#3A3A41`, setas `#D6D6DC`, OK `#FFB020`, fundo de `#1B1B1F` a `#060607`. Sem vermelho e sem letra. O
`ic_launcher_monochrome` é o mesmo desenho em uma cor, para o ícone temático. Print em `kit-icone-do-app.png`.

## Não fazer
- Âmbar ou vermelho como enfeite; segundo tom de destaque.
- Sombra, gradiente ou borda em tecla; fundo cinza-azulado no lugar do preto.
- Entrada escalonada de seções e animação em laço sem aparelho ligado.
- Imagem rasterizada ou emoji no lugar das ilustrações em Compose.
