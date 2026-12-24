---
name: verificar-controles
description: Verifica as telas de controle do RenanRemote (TV, decodificador, som, projetor, ventilador, luz, ar Consul e ar básico) e a barra de troca. Use ao mexer em ui/remote ou nas teclas do kit que elas usam.
---

# Verificar as telas de controle e a barra de troca

1. `source ~/.cloud-setup/env.sh && ./gradlew :app:testDebugUnitTest --console=plain`.
2. `DeviceRemoteTest` precisa estar verde: cada tecla manda o código dela; tecla que o controle não tem não manda nada;
   segurar volume manda 1 toque e depois só repetições; "mais teclas" lista a tecla sem id pelo nome original; ar
   Consul sobe 1 grau, manda o estado novo e grava; modo sem temperatura trava o +; barra de troca troca para o
   aparelho certo; sem emissor nada é registrado e o aviso aparece; ar Consul modelo A acerta o estado ("O ar está
   ligado?") sem enviar nada e o modelo B não pergunta; ar básico marca o modo do estado que o + ou − mandou.
3. Abra os prints `app/build/prints/controle-*.png` e compare com "D · TV" e "D · Ar" de
   `docs/features/controle-universal/prints/prototipo.png` e com o `DESIGN.md`. Os prints usam controles de verdade do
   catálogo: mudança no catálogo pode mudar quais teclas aparecem acesas.
4. Sempre olhe `controle-tv-320`, `controle-tv-fonte-grande`, `controle-tv-poucas-teclas` e `controle-tv-nome-comprido`:
   são os que quebram primeiro.

Regras que os prints têm de mostrar: tecla ausente apagada, nunca escondida; liga/desliga é a única tecla vermelha;
segurar repete só em volume, canal, setas, brilho e trapézio; o ar Consul desligado só deixa o liga/desliga agir.

Só no aparelho (não verificado na VM): se o comando chega ao aparelho, a repetição com a tecla segurada, vibração,
fluidez e a altura da tela com as barras do sistema (celular baixo pode precisar rolar).
