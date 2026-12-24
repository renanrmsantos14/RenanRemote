---
name: verificar-aparelhos
description: Verifica os aparelhos salvos do RenanRemote (arquivo, migração do app antigo), o Início, editar, Sobre e a navegação. Use ao mexer em devices/, ui/home, ui/edit, ui/about, ui/App.kt ou MainActivity.
---

# Verificar aparelhos salvos, Início, editar, Sobre e navegação

1. `source ~/.cloud-setup/env.sh && ./gradlew :app:testDebugUnitTest --console=plain`.
2. Testes que precisam estar verdes:
   - `DeviceStoreTest`: ida e volta do `devices.json` (tecla por protocolo, gravação bruta e ar Consul), mover, arquivo corrompido.
   - `MigrationTest`: quem já usava encontra "TV Samsung" (ligar `P Samsung32 7 2`) e "Ar Consul" com o estado antigo; instalação nova começa vazia; já migrado não muda.
   - `AppTest`: toque longo abre Editar, renomear volta com o nome novo, excluir pede confirmação, liga/desliga do
     cartão manda o código certo e alterna quando o controle tem ligar e desligar separados.
3. Abra os prints em `app/build/prints/`: `inicio`, `inicio-vazio`, `inicio-atualizacao`, `inicio-baixando`, `inicio-falhou`,
   `inicio-sem-emissor`, `inicio-um`, `inicio-compridos`, `editar`, `editar-excluir`, `sobre`. Compare com
   `docs/features/controle-universal/prints/prototipo.png` e o `DESIGN.md`.
4. Sempre olhe `inicio-320` e `inicio-fonte-grande`: são os que quebram primeiro.

O `DeviceStore` muda a lista na hora e grava numa thread própria; nos testes ele recebe `Runnable::run` para gravar
na hora. Falha de gravação ou de leitura não pode derrubar o app (nem na abertura).

Casos de borda: nome e cômodo compridos (reticências, sem quebrar o cartão); cômodo vazio não vira filtro; aparelho
excluído com a tela dele aberta volta ao Início; formato novo do `devices.json` precisa ler o arquivo antigo.

Só no aparelho (não verificado na VM): migração numa atualização real por cima da versão antiga, toque longo com o
dedo, teclado sobre os campos de Editar, aviso de atualização real e o instalador.
