# MobileBoost — Fabric 1.21.11 (Zalith Android target)

Mod client-side de otimização para Minecraft Java no Android, desenvolvido com foco em uso pelo **Zalith Launcher 2**. O projeto usa apenas APIs Fabric/Minecraft; não injeta código no launcher nem altera drivers Android.

## O que esta entrega contém

- HUD minimalista roxo com FPS e estado do modo automático.
- Tela de configurações compacta, com botões grandes e compatíveis com toque.
- Atalho **MobileBoost** adicionado diretamente à tela nativa **Opções → Configurações de vídeo** do Minecraft, sem substituir a tela original.
- Comando de chat `/mobileboost` para abrir o painel sem teclado físico.
- Tecla `O` para abrir o painel e `P` para alternar o modo automático (remapeáveis em Controles).
- Perfis Eco, Equilibrado e Qualidade.
- Detecção conservadora de perfil por recursos que a JVM realmente expõe: quantidade de processadores e heap máximo configurado no launcher.
- Ajuste gradual de distância de renderização com base em amostras de FPS, com intervalo de 10 segundos para evitar mudanças constantes.
- Monitor de FPS com média e menor amostra válida em janelas de 10 segundos; amostras sem FPS válido não contaminam a média.
- Ajustes reversíveis de distância de simulação, distância de entidades, partículas, nuvens e sombras.
- Ponto de restauração salvo em `config/mobileboost.json`, inclusive entre reinicializações.
- GitHub Actions para compilar o JAR automaticamente após enviar o projeto.

## Limites importantes

- O alvo de desenvolvimento e teste é Zalith Launcher 2. O mod não usa uma API privada do Zalith e não consegue alterar diretamente renderer, driver, memória do Android, taxa de atualização ou configurações internas do launcher.
- O perfil não tenta adivinhar o nome comercial do aparelho. A JVM não expõe de forma padronizada o modelo do telefone nem todos os dados de GPU/temperatura.
- Não há leitura de temperatura da bateria/SoC: isso exigiria integração Android nativa fora do ambiente normal de um mod Fabric.
- O monitor de memória mede somente o heap da JVM do Minecraft, não a RAM total do telefone. O mod não tenta “limpar RAM”.
- A distância de simulação em multiplayer pode ser limitada pelo servidor. O mod não consegue otimizar o processamento do servidor remoto.
- A adaptação de FPS só ajusta opções vanilla acessíveis. Não substitui otimizações profundas de renderizador nem promete um número fixo de FPS.
- O Sodium não é dependência obrigatória: a documentação oficial do Sodium informa que camadas de tradução OpenGL comuns no Android não são oficialmente suportadas. O MobileBoost evita forçar essa combinação.

## Compatibilidade-alvo

- Minecraft Java **1.21.11**
- Fabric Loader **0.18.1+**
- Fabric API **0.141.7+1.21.11**
- Java **21**
- Zalith Launcher 2 em Android

O Zalith Launcher 2 oferece instalação de Fabric para instâncias de Minecraft Java. Use uma instância limpa 1.21.11 + Fabric para o primeiro teste e adicione o Fabric API e o MobileBoost à pasta `mods` dessa instância.

## Como colocar no GitHub de uma vez

1. Extraia o ZIP.
2. Crie um repositório vazio no GitHub.
3. Envie **todo o conteúdo da pasta `MobileBoost-Fabric-1.21.11`** para a raiz do repositório (não envie a pasta ZIP dentro de outra pasta).
4. Abra a aba **Actions** do repositório e aguarde a tarefa **Build MobileBoost** terminar.
5. Na execução concluída, baixe o artefato `MobileBoost-Fabric-1.21.11`. Dentro dele estará o JAR compilado.

## Compilar localmente

Requer JDK 21 e Gradle 9.2.1:

```bash
gradle build
```

O JAR remapeado fica em `build/libs/`.

## Instalar no Zalith

1. Crie/abra a instância **Minecraft 1.21.11 + Fabric**.
2. Instale o Fabric API `0.141.7+1.21.11` na mesma instância.
3. Coloque `mobileboost-0.3.0.jar` na pasta `mods` dessa instância.
4. Inicie o jogo. A HUD compacta aparece no canto superior esquerdo.
5. Digite `/mobileboost` no chat para abrir o painel. Também pode usar `O` com teclado ou remapear a tecla em Controles.

## Como o automático se comporta

- No primeiro uso, salva as opções gráficas originais.
- Aplica o perfil selecionado.
- Observa FPS em intervalos de um segundo.
- Se o FPS permanecer baixo por várias amostras, reduz a distância de renderização em um passo.
- Se o FPS permanecer alto por várias amostras, pode aumentar a distância em um passo, respeitando o limite do perfil.
- Ao desligar o automático, restaura as opções originais salvas.

O perfil pode ser alterado no painel. A opção **Aplicar perfil agora** aplica imediatamente e liga o modo automático.

## Configuração

Arquivo: `config/mobileboost.json`. As opções do usuário e os valores originais são gerenciados automaticamente. Faça backup antes de editar manualmente.

## Relato de problemas

Se o jogo fechar, envie o `latest.log` e, se existir, o crash report da instância do Zalith. Para comparar aparelhos, use a mesma versão do Minecraft, mesmo mundo/servidor, mesma distância inicial e mesma configuração de renderer no launcher.


## Atualização 0.3.0

- Integração do atalho MobileBoost na tela nativa de Configurações de vídeo por meio do evento oficial `ScreenEvents.AFTER_INIT` do Fabric Screen API. A tela vanilla continua intacta; o botão abre o painel do mod.
- Correção do cálculo de menor FPS: agora registra o menor valor válido da janela de amostragem, em vez de apenas o último FPS da janela.
- Mantida a API correta de teclas (`KeyBindingHelper`, pacote `client.keybinding.v1`) corrigida na versão 0.2.1.
- O projeto continua sem Mixins invasivos, sem chamadas privadas do Zalith e sem alterações no driver/Android.

## Verificação

O workflow do GitHub Actions executa `clean build` com Java 21 e Gradle 9.2.1. A compilação deve ser considerada aprovada somente quando a execução **Build MobileBoost** terminar com sucesso. O ambiente de preparação deste ZIP não possui acesso de rede ao Maven Central/Fabric Maven, portanto não foi possível executar a mesma resolução de dependências localmente nesta sessão.
