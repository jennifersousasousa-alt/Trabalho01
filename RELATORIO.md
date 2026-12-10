# Relatório: Trabalho 1 – Cópia de arquivos com Processo × Thread

**Disciplina:** Sistemas Operacionais

**Integrantes do grupo:**

1. ______________________________________
2. ______________________________________
3. ______________________________________

---

## 1. Introdução e objetivo

Um sistema operacional oferece duas formas principais de executar tarefas de maneira independente dentro de um programa: criar um **processo** novo ou criar uma **thread** dentro do processo que já existe. As duas servem para "pôr alguém para trabalhar", mas custam coisas diferentes para o sistema.

O objetivo deste trabalho é medir essa diferença na prática com uma tarefa simples: copiar 10 arquivos gerados aleatoriamente. Implementamos duas versões:

- **Versão 1:** cria um **processo** que faz uma chamada de sistema para realizar a cópia;
- **Versão 2:** cria uma **thread** para realizar a cópia.

O experimento foi repetido por 10 rodadas. Calculamos a média, o desvio padrão e a razão entre os tempos para comparar as versões.

## 2. Implementação

O programa foi escrito em Java (só a biblioteca padrão), no pacote `org.example` (pasta `src/main/java/org/example`). As duas versões implementam a mesma interface, `EstrategiaDeCopia`, com o método `copiar(origem, destino)`. Assim o código que mede o tempo é o mesmo para as duas.

### 2.1 Gerador de arquivos

A classe `GeradorDeArquivos` cria 10 arquivos (`arquivo01.bin` … `arquivo10.bin`) em `arquivos/origem`. Para cada arquivo:

- o tamanho é sorteado entre 1 MB e 10 MB;
- o conteúdo é binário aleatório, escrito em blocos de 64 KB preenchidos com `Random.nextBytes`.

O gerador usa `java.util.Random` com **semente fixa (2026)**. Com a mesma semente, os arquivos gerados são sempre os mesmos (mesmo tamanho e mesmo conteúdo), e o experimento pode ser repetido em condições idênticas. Quantidade, tamanhos e semente podem ser mudados pelo menu.

Os arquivos são gerados **uma única vez, antes das rodadas**, e o tempo de geração não entra na medição. Os arquivos usados no experimento foram estes:

| Arquivo | Tamanho |
|---|---:|
| arquivo01.bin | 6,57 MB |
| arquivo02.bin | 4,61 MB |
| arquivo03.bin | 4,23 MB |
| arquivo04.bin | 2,28 MB |
| arquivo05.bin | 8,78 MB |
| arquivo06.bin | 4,58 MB |
| arquivo07.bin | 4,20 MB |
| arquivo08.bin | 8,70 MB |
| arquivo09.bin | 9,40 MB |
| arquivo10.bin | 4,99 MB |
| **Total** | **58,34 MB** |

### 2.2 Versão 1: cópia por processo (`CopiaPorProcesso`)

Para cada arquivo, o programa cria um **novo processo do sistema operacional** com `ProcessBuilder`. Esse processo executa o comando de cópia do próprio sistema:

- no Windows: `cmd /c copy /Y origem destino`;
- no Linux/macOS: `cp origem destino`.

O sistema operacional é detectado automaticamente pela propriedade `os.name` (classe `SistemaOperacional`). Depois de iniciar o processo, o programa lê a saída dele, espera o fim com `waitFor()` e confere o **código de saída**. Se o código não for 0, a cópia é considerada falha e o erro é mostrado junto com a mensagem do comando.

Por baixo, no Windows, a JVM chama `CreateProcess`, que cria o processo do `cmd.exe`; o comando interno `copy` faz então as chamadas de sistema de leitura e escrita do arquivo. No Linux, a JVM usa `fork`/`posix_spawn` + `exec` para carregar o programa `cp`.

### 2.3 Versão 2: cópia por thread (`CopiaPorThread`)

Para cada arquivo, o programa cria uma **nova `Thread`** e passa para ela uma `TarefaDeCopia` (um `Runnable`). A thread abre o arquivo com `FileInputStream`, cria a cópia com `FileOutputStream` e transfere os dados com um buffer de 64 KB. A thread principal inicia a thread com `start()` e espera o fim com `join()`.

Uma exceção lançada dentro de uma thread não chega sozinha a quem a criou. Por isso a `TarefaDeCopia` guarda o erro, e depois do `join()` a thread principal chama `lancarErroSeHouver()`, que relança o erro como `IOException` com o nome do arquivo.

### 2.4 Mesma granularidade nas duas versões

As duas versões trabalham com a **mesma granularidade**: **um processo por arquivo** na versão 1 e **uma thread por arquivo** na versão 2, e nos dois casos **um arquivo é copiado de cada vez**: cria, espera terminar e só então passa para o próximo.

Escolhemos assim para a comparação ser justa. Se a versão com threads copiasse os 10 arquivos ao mesmo tempo e a de processos um por um, estaríamos medindo "paralelo × sequencial", não "thread × processo". Do mesmo jeito, se a versão 1 criasse um único processo para copiar os 10 arquivos, o custo de criação apareceria uma vez só, e não dez. Com a mesma granularidade, as duas versões criam 10 unidades de execução e copiam os mesmos 58,34 MB. A diferença de tempo vem então do custo de usar processo ou thread.

### 2.5 Verificação das cópias

Depois de cada medição, a classe `VerificadorDeCopia` compara cada cópia com o original: primeiro o **tamanho** e depois o **hash SHA-256**. O hash dos originais é calculado uma vez só, no início. Se alguma cópia não conferir, a rodada falha com uma mensagem que informa a rodada, a versão e o arquivo. No experimento abaixo, **todas as 220 cópias conferiram** (10 arquivos × 2 versões × 11 rodadas, contando o aquecimento).

## 3. Metodologia

### 3.1 Ambiente

| Item | Valor |
|---|---|
| Processador | Intel Core i3-10100F @ 3,60 GHz (4 núcleos, 8 threads) |
| Memória RAM | 8 GB |
| Disco | SSD SATA (Pichau Gaming PG256X), onde fica o projeto |
| Sistema operacional | Microsoft Windows 11 Pro (versão 10.0, amd64) |
| Java | Java 25.0.4.1 (Oracle Corporation) |
| Comando de cópia da versão 1 | `cmd /c copy /Y origem destino` |

### 3.2 Parâmetros do experimento

| Parâmetro | Valor |
|---|---|
| Quantidade de arquivos | 10 |
| Tamanho de cada arquivo | aleatório, entre 1 MB e 10 MB |
| Tamanho total copiado por rodada | 58,34 MB |
| Semente do gerador | 2026 |
| Rodadas medidas | 10 |
| Rodada de aquecimento | 1 (não entra na média) |

### 3.3 Procedimento

1. Os 10 arquivos foram gerados uma vez, antes de tudo.
2. O hash SHA-256 de cada original foi calculado.
3. Foi feita **uma rodada de aquecimento**, igual às outras, mas sem entrar nas estatísticas. Ela serve para a JVM carregar e otimizar as classes e para os arquivos de origem entrarem no cache de disco do sistema. Sem ela, a primeira rodada seria mais lenta e distorceria a média.
4. Em cada uma das 10 rodadas, as duas versões foram executadas, **alternando a ordem**: nas rodadas ímpares o processo executou primeiro e nas pares a thread. Assim nenhuma versão fica sempre com o cache "mais quente" ou "mais frio" deixado pela outra.
5. Para cada versão, em cada rodada:
   - a pasta de destino da versão (`arquivos/destino-processo` ou `arquivos/destino-thread`) foi apagada e recriada **antes** da medição, fora do tempo medido;
   - o tempo total para copiar os 10 arquivos foi medido com `System.nanoTime()` (um relógio monotônico, próprio para medir intervalos);
   - **depois** da medição, todas as cópias foram verificadas (tamanho e SHA-256).

O experimento foi executado com `java -cp bin org.example.Main --experimento`. A saída completa está em `saida_experimento.txt` e os números em `resultados.csv`.

## 4. Resultados

### 4.1 Tempo de cada rodada (ms)

| Rodada | Executou primeiro | Processo (ms) | Thread (ms) |
|---:|---|---:|---:|
| 1 | Processo | 365,882 | 76,418 |
| 2 | Thread | 344,559 | 66,761 |
| 3 | Processo | 350,317 | 55,954 |
| 4 | Thread | 359,779 | 65,935 |
| 5 | Processo | 355,396 | 182,454 |
| 6 | Thread | 411,131 | 55,417 |
| 7 | Processo | 400,960 | 58,608 |
| 8 | Thread | 360,047 | 96,291 |
| 9 | Processo | 356,877 | 61,788 |
| 10 | Thread | 347,137 | 113,958 |

### 4.2 Estatísticas (ms)

| Estatística | Processo | Thread |
|---|---:|---:|
| Média | **365,209** | **83,359** |
| Desvio padrão (amostral) | 22,569 | 39,666 |
| Menor tempo | 344,559 | 55,417 |
| Maior tempo | 411,131 | 182,454 |
| Média por arquivo | 36,521 | 8,336 |

### 4.3 Comparação

- **A versão com thread foi 4,38 vezes mais rápida** que a versão com processo (365,209 ms ÷ 83,359 ms).
- A thread venceu em **todas as 10 rodadas**. Mesmo o pior tempo da thread (182,454 ms) ficou bem abaixo do melhor tempo do processo (344,559 ms).
- Em média, cada arquivo custou cerca de **28,2 ms a mais** na versão com processo ((365,209 − 83,359) ÷ 10).
- Vazão média: cerca de **700 MB/s** com thread (58,34 MB em 83 ms) e cerca de **160 MB/s** com processo (58,34 MB em 365 ms).
- A ordem de execução quase não mudou o resultado. O processo teve média de 365,9 ms quando executou primeiro e 364,5 ms quando executou depois. A thread teve 79,7 ms quando executou primeiro e 87,0 ms quando executou depois. Essas variações são pequenas perto da diferença entre as versões.

## 5. Análise: por que a thread foi mais rápida?

A quantidade de dados copiada é a mesma nas duas versões, e as duas leem e escrevem os arquivos pelas mesmas chamadas de sistema de entrada e saída. O que muda é **tudo o que acontece em volta da cópia**.

**1. Custo de criar um processo e carregar um programa.** Para cada arquivo, a versão 1 pede ao Windows um processo novo. O sistema precisa criar as estruturas do processo, montar um **espaço de endereçamento** novo, carregar o executável `cmd.exe` e as bibliotecas (DLLs) de que ele depende, inicializá-las, criar a thread principal do novo processo e montar os canais (pipes) de entrada e saída que a JVM usa para conversar com ele. Depois disso, o `cmd` ainda interpreta a linha de comando antes de chamar o `copy`. No fim, o processo é destruído e o sistema libera tudo isso. Isso se repete 10 vezes por rodada. Os cerca de 28 ms a mais por arquivo que medimos são, quase todos, esse custo fixo: a cópia em si é parecida nas duas versões.

**2. Custo de criar uma thread.** Criar uma thread é bem mais barato. O sistema só precisa de uma pilha e de uma estrutura de controle. Não há programa para carregar, nem espaço de endereçamento novo, nem pipes. A thread já nasce dentro da JVM, com as classes carregadas e acesso aos mesmos objetos.

**3. Memória compartilhada × espaço de endereçamento separado.** As threads de um processo **compartilham a mesma memória**: a thread de cópia recebe os caminhos dos arquivos como objetos Java comuns, e o erro, se houver, volta para a thread principal pela própria memória (um campo da `TarefaDeCopia`). Um processo tem **espaço de endereçamento separado**: o processo pai não enxerga a memória do filho. Por isso a informação precisa atravessar essa fronteira com ajuda do sistema operacional, na forma de argumentos de linha de comando na criação, saída de texto por um pipe e o código de saída no fim. Esse isolamento protege um processo do outro, mas custa tempo.

**4. Troca de contexto.** As duas versões causam trocas de contexto: a thread principal fica bloqueada esperando (`join` ou `waitFor`) enquanto a outra trabalha. Mas trocar entre threads do mesmo processo é mais leve, porque o espaço de endereçamento continua o mesmo. Trocar para outro processo exige trocar as tabelas de páginas e perde parte do que estava nos caches de tradução de endereços (TLB) e no cache do processador. A versão 1 ainda tem mais trocas, porque envolve três atores (JVM, `cmd.exe` e o próprio Windows) em vez de dois.

**5. Efeito do cache de disco.** Depois do aquecimento, os 58 MB de origem já estão no **cache de arquivos** do Windows, na memória RAM. As leituras quase não tocam o SSD, e as escritas também vão primeiro para o cache, sendo gravadas no disco depois. Por isso a thread alcança cerca de 700 MB/s, acima do que um SSD SATA consegue sustentar (cerca de 500 MB/s). Isso torna o custo de criar o processo ainda mais visível: como a cópia em si fica rápida, o custo fixo de cada processo vira a maior parte do tempo. Com arquivos muito maiores, que não coubessem no cache, o tempo do disco cresceria nas duas versões e a razão entre elas diminuiria. A alternância da ordem e a rodada de aquecimento serviram justamente para que esse cache favorecesse igualmente as duas versões.

**6. Variação dos tempos.** O desvio padrão da thread (39,7 ms) é maior em valor absoluto que o do processo (22,6 ms), por causa de duas rodadas fora do padrão (5 e 10, com 182 ms e 114 ms). Sem essas duas, a média da thread seria de cerca de 67 ms. Como os tempos da thread são pequenos, qualquer interferência externa pesa muito proporcionalmente, por exemplo: o Windows gravando em disco os dados que estavam no cache, o antivírus verificando os arquivos recém-criados, o coletor de lixo da JVM ou outros programas usando a CPU. Mesmo assim, a pior rodada da thread foi melhor que a melhor rodada do processo, então a conclusão não depende dessas oscilações.

## 6. Vantagens e desvantagens

### Processo

| Vantagens | Desvantagens |
|---|---|
| **Isolamento:** cada processo tem sua própria memória; se ele travar ou corromper dados, o programa principal não é afetado | **Criação cara:** criar o processo, carregar o programa e destruí-lo leva milissegundos (≈ 28 ms por arquivo aqui) |
| Permite reaproveitar programas prontos do sistema (`copy`, `cp`) sem reescrever nada | **Comunicação difícil:** os dados só passam por argumentos, pipes, arquivos ou código de saída |
| Mais seguro: o sistema pode dar permissões e limites diferentes para cada processo | Usa mais memória (espaço de endereçamento e programa carregado para cada um) |
| Uma falha grave fica restrita ao processo que falhou | Depende do sistema operacional: o comando muda entre Windows e Linux/macOS |
| | Troca de contexto entre processos é mais cara |

### Thread

| Vantagens | Desvantagens |
|---|---|
| **Criação barata:** só pilha e estrutura de controle, sem carregar programa | **Sem isolamento:** um erro grave em uma thread pode derrubar o processo inteiro |
| **Memória compartilhada:** comunicação direta pelas variáveis do programa | Acesso concorrente a dados compartilhados exige sincronização (risco de condições de corrida e deadlocks) |
| Troca de contexto mais leve (mesmo espaço de endereçamento) | Exceções dentro da thread precisam ser capturadas e repassadas manualmente (como fizemos com `TarefaDeCopia`) |
| Código portátil: a mesma cópia em Java funciona em qualquer sistema | Mais difícil de depurar quando há várias threads ao mesmo tempo |

## 7. Conclusão

Na nossa máquina (Windows 11, Intel Core i3-10100F, SSD SATA), copiar 10 arquivos aleatórios que somam 58,34 MB levou em média **365,209 ms usando um processo por arquivo** e **83,359 ms usando uma thread por arquivo**. A versão com thread foi **4,38 vezes mais rápida** e venceu em todas as 10 rodadas. Todas as cópias foram verificadas por tamanho e SHA-256.

O trabalho de copiar os dados é praticamente o mesmo nas duas versões. A diferença está no custo de criar, gerenciar e destruir a unidade de execução: um processo precisa de espaço de endereçamento próprio, carregar um programa e se comunicar por mecanismos do sistema operacional, enquanto uma thread nasce leve, dentro do processo que já existe, e compartilha a memória dele. Quando a tarefa de cada unidade é curta, como copiar um arquivo de poucos megabytes que já está no cache, esse custo fixo domina o tempo total.

Na prática, threads são a melhor escolha para dividir tarefas curtas e frequentes dentro de um mesmo programa. Processos valem a pena quando se precisa de isolamento e segurança, ou quando se quer reaproveitar um programa externo pronto, aceitando um custo maior por cada execução.
