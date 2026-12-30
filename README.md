# Backrooms: Nível 0 (Minecraft 1.12.2, Forge)

Código-fonte com texturas e sons provisórios gerados por script. **Ainda não foi compilado nem testado no jogo.**

## Gerar o .jar pelo GitHub
1. Crie um repositório e envie **o conteúdo** desta pasta (o `build.gradle` deve ficar na raiz).
2. Confira se `.github/workflows/build.yml` foi enviado (o envio pelo navegador pode ignorar pastas ocultas; nesse caso use *Add file > Create new file* e cole o conteúdo).
3. Abra a aba **Actions**, espere "Compilar mod" terminar e baixe o artefato **nivelzero-jar**.
4. Dentro dele, use `nivelzero-1.0.0.jar` (não os que terminam em `-dev` ou `-sources`) na pasta `mods` de um Forge 1.12.2 (14.23.5.2847 ou mais novo).

No computador: Java 8 e 21 e Gradle 8.10.2 instalados, depois `gradle build`.

## No jogo
- `/backrooms entrar` (precisa de cheats/OP) ou sofra sufocamento dentro de um bloco.
- `/backrooms sair`
- `/backrooms memoria louise|julius|alternar`
- Baús no Nível 0 têm pepitas, gravetos e bancada. Cano: coluna de pepita, graveto, pepita.
- Contra uma ilusão: botão direito com o cano.

## Diferenças em relação ao documento de concepção
Ficaram de fora: diário e porta de saída, Água de Amêndoas, Fios Viscosos, conquistas, salas especiais (corredor, quarto da infância), eventos sonoros raros, virar a cabeça da boneca, atravessar colega com portas extras interativas e animações detalhadas do verme. As cenas de trauma são versões simples, feitas com formas e texto.
