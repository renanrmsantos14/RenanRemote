# Gerador do catálogo

Transforma o [Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB) (CC0) e as tabelas de `extras/` no catálogo que vai dentro do app, em `app/src/main/assets/catalogo/`. O asset é gerado: mudança à mão se perde.

```sh
python3 tools/catalogo/gerar.py --fonte <pasta do Flipper-IRDB>
```

- A fonte precisa estar no commit fixado em `COMMIT` (topo do `gerar.py`); `--qualquer-commit` pula a conferência.
- `--sem-id N` lista os N nomes de tecla sem id mais comuns de cada tipo: é por aí que a tabela cresce.
- Duas rodadas sobre a mesma fonte dão arquivos idênticos.
- Depois de gerar: `./gradlew :core:test --rerun` (o Gradle não vê o asset como entrada do teste).

## Nomes de tecla

`nomes.json` diz, por id, quais nomes da base o significam. A seção `comum` vale para todos os tipos; a do tipo vale mais que ela (`red` é tecla colorida na TV e cor na luz). A comparação ignora maiúsculas, acentos e separadores, e lê `+`/`-` como `up`/`down`. Id novo entra também no enum `Key` (o gerador confere). Num perfil, só a primeira tecla de cada id fica com ele; as repetidas mantêm o nome original.

## Marcas que a base não tem (`extras/`)

`extras/smartir/` guarda tabelas de ar-condicionado do [SmartIR](https://github.com/smartHomeHub/SmartIR) (MIT), copiadas sem mudança do commit `3dca407e3c475b57c02c08b97ae521a4ef0bbf43` (`codes/climate/<número>.json`). Hoje só a `2620.json`, do Komeco: o sinal é o do protocolo do Midea.

Cada tabela vira um perfil de ar com desligar, frio e calor grau a grau, e seco, ventilar e auto num grau só (23), sempre com a ventilação automática, que é o que o controle básico do app sabe mostrar. Os sinais vêm no formato do Broadlink (Base64) e saem como gravação bruta em 38 kHz.

Para trazer outra marca: copie o `.json` do mesmo commit para a pasta, rode o gerador e confira no teste do catálogo. Tabela sem ventilação `auto` ou sem os modos acima faz o gerador parar com erro.

## Controle ZH/JT-03 (ar Komeco)

O Komeco Maxime vem com o controle ZH/JT-03, de fábrica Chigo. A base só tem esse sinal gravado em parte (`ACs/Chigo/Chigo_KRF-51G_79F.ir`: frio de 16 a 24, calor de 22 a 30), então o gerador monta o perfil pela regra do sinal, sem arquivo de entrada: 6 bytes, cada um depois do seu inverso (temporizador, luz e turbo, último botão apertado, liga e ventilação, modo e grau, número do controle). Os tempos e os bytes são os das gravações; só o grau muda, de 16 a 32.

O teste do catálogo compara o perfil com a gravação do Chigo KRF-51G: as 20 teclas em comum saem iguais. Os graus que essa gravação não tem (até o 32, que usa um bit a mais) foram conferidos à mão contra a tabela `codes/climate/1581.json` do SmartIR, gravada de um controle Chigo: os 34 estados de frio e calor saem iguais, tirando o byte do último botão no grau 16. Outro controle da mesma família (número `0xA5` e soma no fim, como o `Chigo CS-21H3A-B155AF`) é outro sinal: não sai desta regra.

## A mesma fábrica com outra marca

Quem adiciona um aparelho escolhe a marca escrita nele, não a da fábrica. `ALSO_SOLD_AS`, no gerador, repete um perfil da base em outra marca: o `Chigo CS-21H3A-B155AF` aparece também em Komeco, que assim testa os dois sinais da fábrica Chigo e o do SmartIR.

O assistente testa os códigos de uma marca na ordem do arquivo (marca, depois modelo). `TESTED_FIRST` põe um perfil à frente dos outros da marca: no Komeco, o do ZH/JT-03, que é o controle confirmado num aparelho de verdade.

## Formato

Um arquivo UTF-8 por tipo (`tv`, `som`, `decodificador`, `projetor`, `ventilador`, `luz`, `ar`), um registro por linha, campos separados por tabulação:

```text
P	<marca>	<modelo>	<caminho na fonte>
K	<id ou vazio>	<nome original>	<código no texto do IrCode>
```

Cada `K` pertence ao último `P`. O leitor ignora registro que não conhece.

Gravação bruta com mais de 2 s (o máximo que o Android transmite de uma vez) é tecla segurada: fica só o primeiro quadro, até a primeira pausa de 20 ms. Se não há essa pausa ou o quadro é curto demais para ser um comando, a tecla fica de fora.

`indice.txt` traz o commit da fonte e, por tipo, `tipo, marcas, perfis, teclas`.

## Licença

Os códigos vêm do Flipper-IRDB, publicado em CC0 1.0 (domínio público), e do SmartIR, publicado na licença MIT: o texto dela está em `extras/smartir/LICENSE` e, no app, em Sobre (`app/src/main/assets/licencas/smartir-mit.txt`).
