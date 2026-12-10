# Atividade Prática 3 - Algoritmos em Grafos (BCC6001)

Alocação máxima de candidatos às vagas disponíveis com capacidades individuais por vaga e limites globais por departamento, utilizando o algoritmo de fluxo máximo de Ford-Fulkerson.

## Requisitos

- JDK 11 ou superior (`javac` e `java` no PATH)
- `make`

## Estrutura do projeto

```
.
├── data
│   ├── candidatos-vagas.txt       # instância de entrada
│   └── output/                    # resultados gerados (saida.txt)
├── src
│   ├── Graph.java                 # estrutura de dados do grafo (reaproveitada)
│   ├── FordFulkerson.java         # algoritmo de Ford-Fulkerson (BFS + matrizes de capacidade/fluxo)
│   ├── AlocacaoCandidatos.java    # modelagem da rede, resolução, verificação e saída
│   └── utils/                     # Bag, In, Stack, StdIn, StdOut
├── out/                           # classes compiladas (gerada pelo make)
├── Makefile
└── README.md
```

## Compilação

A partir da raiz de `atividade-pratica-3`:

```bash
make compile
```

## Execução

Executar com o arquivo padrão (`data/candidatos-vagas.txt`), gerando `data/output/saida.txt` e exibindo o relatório de verificação por vaga e por departamento:

```bash
make run
```

Ou informando outro arquivo dentro de `data/`:

```bash
make run candidatos-vagas.txt
```

Manualmente, sem o Makefile:

```bash
java -cp out AlocacaoCandidatos data/candidatos-vagas.txt data/output/saida.txt
```

## Limpeza

```bash
make clean
```

## Modelagem da Rede de Fluxo e Recuperação das Alocações

A rede de fluxo é construída como um grafo direcionado com $2 + C + V + D$ vértices:

- **Fonte ($s$)**: vértice `0`.
- **Candidatos ($c \in [0, C-1]$)**: vértices `1 + c`.
- **Vagas ($v \in [0, V-1]$)**: vértices `1 + C + v`.
- **Departamentos ($d \in [0, D-1]$)**: vértices `1 + C + V + d`.
- **Sumidouro ($t$)**: vértice `1 + C + V + D`.

### Arestas e Capacidades

1. **$s \to c$ (capacidade `1`)**: garante que cada candidato ocupe no máximo uma vaga.
2. **$c \to v$ (capacidade `1`)**: criada apenas para os pares de aptidão $(c, v)$ presentes na entrada, restringindo o candidato às vagas para as quais está apto.
3. **$v \to d$ (capacidade `capacidade(v)`)**: conecta cada vaga ao seu respectivo departamento $d$, garantindo que a vaga não ultrapasse sua capacidade individual.
4. **$d \to t$ (capacidade `limite(d)`)**: limita a soma de candidatos alocados em todas as vagas pertencentes ao departamento $d$ ao seu limite global de contratações.

### Recuperação das Alocações

Como todas as capacidades são inteiras, o algoritmo de Ford-Fulkerson produz um fluxo inteiro ótimo:

- Para cada candidato $c$ (em ordem crescente de índice), verifica-se qual aresta de saída $c \to v$ possui fluxo igual a `1`; esse par $(c, v)$ representa a alocação do candidato.
- A quantidade alocada em cada vaga $v$ é obtida diretamente pelo fluxo na aresta $v \to d$.
- O total alocado em cada departamento $d$ é obtido diretamente pelo fluxo na aresta $d \to t$.
- O valor do fluxo máximo $F$ corresponde ao número máximo de candidatos alocados.
