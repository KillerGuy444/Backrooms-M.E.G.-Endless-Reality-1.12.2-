# Backrooms | M.E.G. Endless Reality (Minecraft 1.12.2, Forge)

Código-fonte com texturas e sons provisórios gerados por script. **Ainda não foi compilado nem testado no jogo.**

## Gerar o .jar pelo GitHub
1. Crie um repositório e envie **o conteúdo** desta pasta (o `build.gradle` deve ficar na raiz).
2. Confira se `.github/workflows/build.yml` foi enviado (o envio pelo navegador pode ignorar pastas ocultas; nesse caso use *Add file > Create new file* e cole o conteúdo).
3. Abra a aba **Actions**, espere "Compilar mod" terminar e baixe o artefato **backroomsmeg-jar**.
4. Dentro dele, use `backroomsmeg-27.1.jar` (não os que terminam em `-dev` ou `-sources`) na pasta `mods` de um Forge 1.12.2 (14.23.5.2847 ou mais novo).

No computador: Java 8 e 21 e Gradle 8.10.2 instalados, depois `gradle build`.

## No jogo (27.1)
- Entre pelas salas amarelas no Overworld (pise no carpete instável) ou com `/backrooms entrar`.
- Saia pelo elevador em X=0, Z=0 (fique 2 segundos dentro). `/backrooms sair` continua disponível.
- Use um mundo novo: o terreno já gerado não muda.

## Mudancas na 27.1
- Novo papel de parede, cano 3D (1 de dano), quatro tipos de entrada, `/locate backrooms no_clip`, elevador leva a um lugar aleatorio.

## Mudancas na 27.1
- Novo nome, Carne de Vermezinho, passagens 1x2, baus de recursos, menos vermes e sem ataque durante o trauma.

## Mudancas na 27.1
- Bacteria, novo portal, hitbox do Vermezinho, ajustes do Cano, baus e estruturas.

## Mudancas na 27.1
- Novas chances de estruturas, baus e mobs, elevador protegido, Coracao do Bacteria e rugido grave.

## Mudancas na 27.1
- Entradas a cada 30 chunks e 7 formatos, novas texturas de piso e teto, setas e escritas nas paredes, Fio e Garra da Bacteria.

## Mudancas na 27.1
- Entradas em grade de 30 chunks, mais mensagens, sangue, elevador 3D, musica, sem hotbar no trauma, novos drops.

## Mudancas na 27.1
- Novo piso de teleporte, 7 salas, Ladrao de Pele, Pele e Manto de Pele, novas chances das mensagens.

## Mudancas na 27.1
- Novas chances das salas, vazio nas Rooms 4 e 8, Manto esconde o jogador, berro do Ladrao de Pele e conquistas.

## 27.1
- Cenario indestrutivel, cama explosiva, ajustes de som e atmosfera, void sem rocha-mae, idiomas pt, en e es, 4 novas conquistas.

## 27.1
- Comandos /locate structure_backrooms e passage_backrooms, void sem paredes, conquistas reorganizadas.
- Musica: para usar a sua, converta para OGG (de preferencia mono) e substitua
  `src/main/resources/assets/backroomsmeg/sounds/musica.ogg`. O mod toca 14 s em volume medio, depois baixo, em loop.
  So use musica que voce tenha permissao para distribuir.

## 27.1
- Lampada quadrada, areas sem luz com transicao, falhas na tela, Loucura, Cerebro, novo Ladrao de Pele e espiao nas quinas.

## 27.1
- Carpete sem lados pretos, void em uma camada, Loucura alterna o lado, da zoom e aumenta as falhas.

## 27.1
- Leite cura a Loucura, nova ambiencia, Verme da Memoria, sons de morte, 3 conquistas, easter egg do Level 1, setas 35%, spawn 60/20/20.
- Tema opcional: `assets/backroomsmeg/sounds/tema.ogg` (no mod ou em um pacote de recursos). Use apenas audio que voce tem permissao para distribuir.

## 27.1
- Id do mod: backroomsmeg (mundos antigos perdem os blocos e itens). Apague a pasta antiga assets/nivelzero no GitHub.
- Nova Bacteria, texturas planas do Cerebro e da Pele, 2 conquistas, Ladrao de Pele com 2,5 blocos, missao das 5 bonecas.
- /backrooms sair agora exige cheats.

## 27.1
- Caixa de missao, porta do elevador com cena, vultos e alucinacoes, novos modelos da Boneca e da Garra, cegueira na Loucura V, Smilers.

## 27.1
- Faixas por pacote de recursos (`tema.ogg` e `elevador.ogg`), que nao faz parte deste repositorio.

## 27.1 (primeira release)
- Porta do elevador sem linhas, falas ao entrar, Room 9.
