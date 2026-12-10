# Trabalho 1: Cópia de arquivos com Processo × Thread

Trabalho de Sistemas Operacionais. O programa gera 10 arquivos aleatórios e os copia de duas formas:

- **Versão 1 (Processo):** para cada arquivo, cria um processo do sistema operacional que executa o comando de cópia do sistema (`cmd /c copy /Y` no Windows, `cp` no Linux/macOS).
- **Versão 2 (Thread):** para cada arquivo, cria uma thread Java que faz a cópia com `FileInputStream`/`FileOutputStream` e um buffer de 64 KB.

O experimento roda 10 rodadas, mede o tempo de cada versão, confere as cópias com SHA-256 e calcula média, desvio padrão, menor e maior tempo e a razão entre as médias.

## Requisitos

- Java 8 ou mais recente (JDK, por causa do `javac`). Só a biblioteca padrão é usada.
- Funciona no Windows, no Linux e no macOS: o sistema operacional é detectado automaticamente.

## Como compilar

Na pasta raiz do projeto:

```
javac -encoding UTF-8 -d bin src/main/java/org/example/*.java
```

No Prompt de Comando (cmd) do Windows, se o `*` não for expandido, use `src\main\java\org\example\*.java`.

Como as classes estão em `src/main/java/org/example`, o projeto também abre direto no IntelliJ (projeto Maven): basta executar a classe `org.example.Main`.

## Como rodar

Com menu interativo:

```
java -cp bin org.example.Main
```

```
1) Gerar os arquivos aleatórios
2) Rodar o experimento completo
3) Alterar configurações
0) Sair
```

Direto, sem menu (gera os arquivos se ainda não existirem e roda tudo):

```
java -cp bin org.example.Main --experimento
```

Para salvar a saída em um arquivo de texto com acentos em UTF-8 (Java 18 ou mais recente):

```
java -Dstdout.encoding=UTF-8 -cp bin org.example.Main --experimento > saida_experimento.txt
```

Arquivos criados durante a execução:

| Caminho | Conteúdo |
|---|---|
| `arquivos/origem` | os 10 arquivos aleatórios (`arquivo01.bin` … `arquivo10.bin`) |
| `arquivos/destino-processo` | cópias feitas pela versão 1 |
| `arquivos/destino-thread` | cópias feitas pela versão 2 |
| `resultados.csv` | tempos e estatísticas (separador `;` e vírgula decimal, abre direto no Excel) |

## Configurações padrão

| Item | Valor | Pode mudar pelo menu? |
|---|---|---|
| Quantidade de arquivos | 10 | sim |
| Tamanho mínimo / máximo | 1 MB / 10 MB | sim |
| Número de rodadas | 10 | sim |
| Semente do gerador | 2026 | sim |

## Estrutura das classes (pacote `org.example`, em `src/main/java/org/example`)

| Classe | Responsabilidade |
|---|---|
| `Main` | Menu, argumento `--experimento` e ligação entre as partes |
| `Configuracao` | Quantidade de arquivos, tamanhos, rodadas, semente e pastas, com validação |
| `Teclado` | Leitura de números digitados pelo usuário |
| `GeradorDeArquivos` | Cria os arquivos com conteúdo e tamanho aleatórios a partir da semente |
| `EstrategiaDeCopia` | Interface comum: `nome()` e `copiar(origem, destino)` |
| `CopiaPorProcesso` | Versão 1: um processo do SO por arquivo (`ProcessBuilder`, `waitFor`, código de saída) |
| `CopiaPorThread` | Versão 2: uma thread por arquivo (`start`, `join`, repassa erros da thread) |
| `TarefaDeCopia` | O `Runnable` executado pela thread; copia com buffer e guarda o erro, se houver |
| `SistemaOperacional` | Detecta o SO e monta o comando de cópia (`cmd /c copy /Y` ou `cp`) |
| `Experimento` | Aquecimento, rodadas, alternância da ordem, medição com `System.nanoTime` |
| `ResultadoDaRodada` | Tempo de uma versão em uma rodada e a ordem em que ela executou |
| `VerificadorDeCopia` | Compara tamanho e SHA-256 de cada cópia com o original |
| `CopiaInvalidaException` | Erro lançado quando uma cópia não confere com o original |
| `Estatisticas` | Média, desvio padrão amostral, menor, maior e média por arquivo |
| `Relatorio` | Tabelas no console e gravação do `resultados.csv` |
| `Formatacao` | Números com vírgula decimal (padrão brasileiro) |
| `Pastas` | Apagar e recriar pastas |

## Decisões de implementação

- **Mesma granularidade nas duas versões.** Cada versão cria **um processo ou uma thread por arquivo** e copia **um arquivo de cada vez** (cria, espera terminar, passa para o próximo). Assim as duas fazem exatamente o mesmo trabalho, e a diferença medida vem do custo de usar processo ou thread, não de uma versão ter paralelismo e a outra não.
- **Interface comum (`EstrategiaDeCopia`).** O experimento não sabe qual versão está rodando: chama `copiar` do mesmo jeito para as duas, e o código de medição é o mesmo.
- **Arquivos reproduzíveis.** O gerador usa `java.util.Random` com semente fixa, então a mesma semente gera sempre os mesmos arquivos (mesmos tamanhos e mesmo conteúdo). Os arquivos são gerados uma vez, antes das rodadas, e esse tempo não é medido.
- **O que entra na medição.** Só a cópia dos 10 arquivos, medida com `System.nanoTime`. Apagar e recriar a pasta de destino acontece antes; a verificação SHA-256 acontece depois. Nenhuma das duas entra no tempo.
- **Verificação de todas as cópias.** Depois de cada medição, cada cópia é comparada com o original pelo tamanho e pelo SHA-256. O hash dos originais é calculado uma vez só, no início. Se alguma cópia não conferir, o experimento para com uma mensagem dizendo a rodada, a versão e o arquivo.
- **Justiça na comparação.** Há uma rodada de aquecimento (que carrega as classes, aquece a JVM e coloca os arquivos de origem no cache de disco) que não entra na média. A ordem alterna: rodadas ímpares começam pelo processo e as pares pela thread.
- **Saída do processo.** A saída do comando de cópia é lida até o fim antes do `waitFor`, para o processo nunca travar com o buffer de saída cheio, e é mostrada na mensagem de erro se o código de saída não for 0.
- **Caminhos relativos.** Os caminhos passados ao `cmd`/`cp` são relativos à pasta do projeto, o que evita problemas com espaços em caminhos absolutos no `cmd`.
- **Compatível com Java 8.** Não há `var`, records nem APIs posteriores ao Java 8.
