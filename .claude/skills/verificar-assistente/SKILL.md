---
name: verificar-assistente
description: Verifica o assistente de adicionar aparelho do RenanRemote (tipo, marca, teste por tentativa, desempate, nome). Use ao mexer em ui/add ou nos candidatos do catálogo.
---

# Verificar o assistente de adicionar aparelho

1. `source ~/.cloud-setup/env.sh && ./gradlew :core:test :app:testDebugUnitTest --console=plain`.
2. Testes que precisam estar verdes:
   - `AddDeviceStateTest` (lógica, com o catálogo de verdade): TV Samsung começa por `P Samsung32 7 2`; "Não" avança;
     "Sim" pede desempate e o aparelho sai completo; marca de um candidato só vai direto ao nome; busca automática
     percorre todos os códigos; todos "Não" cai em "Nenhum funcionou"; Consul tem 2 candidatos; voltar recua um passo;
     sem emissor nada é enviado nem respondido.
     Controle que o catálogo repete em outra marca (Komeco e Chigo) conta uma vez só na busca automática.
   - `AddDeviceScreenTest` (tela): caminho feliz inteiro, sair, voltar do sistema, catálogo vazio, falha de leitura e
     toque duplo no "Sim, funcionou" (o "Salvar" nasce no mesmo lugar e só vale meio segundo depois).
3. Abra os prints `app/build/prints/adicionar-*.png` e compare com a tela "D · Adicionar aparelho" de
   `docs/features/controle-universal/prints/prototipo.png`: etapas no topo, ilustração, ondas, tecla grande, contador
   e barra, pergunta e os dois botões.
4. Sempre olhe `adicionar-teste-320` e `adicionar-teste-fonte-grande`: a pergunta e os botões têm de caber.

Casos de borda: a instrução muda com a tecla de teste (tecla que só liga pede o aparelho desligado; o Consul pede
o ar desligado nos dois modelos, porque o A só inverte); o desempate pede o aparelho ligado; resposta sem
envio não conta; marca de nome comprido; mudança no catálogo muda a contagem de candidatos (o teste lê o arquivo real).

Só no aparelho (não verificado na VM): se o código comanda o aparelho de verdade, vibração, animação dos anéis e
ondas, teclado no passo do nome e a fluidez da busca automática.
