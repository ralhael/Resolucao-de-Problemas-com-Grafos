# Marco 4 — Adaptação e Integração (`Main.java`)

## 1. Visão Geral da Integração

Para resolver o problema **Download Speed** (CSES) em ambiente de juiz online e repositório acadêmico sem depender do arquivo externo `algs4.jar`, as três classes essenciais da biblioteca de referência de Sedgewick & Wayne (`FlowEdge`, `FlowNetwork` e `FordFulkerson`) foram consolidadas como classes internas estáticas (`static class`) dentro de um único arquivo executável: **`Main.java`**.

Essa arquitetura elimina problemas de *classpath*, declarações de pacotes (`package algs4`) e dependências externas, garantindo compilação e execução diretas em qualquer instalação padrão do JDK.

---

## 2. Estrutura do Repositório e Dependências

Todas as dependências diretas necessárias para a execução estão contidas na própria biblioteca padrão do Java (`java.io.*` e `java.util.*`) e encapsuladas dentro de `Main.java`:

```text
projeto-fluxo-maximo/
├── Main.java          # Implementação completa (FlowEdge, FlowNetwork, FordFulkerson e main)
├── input.txt          # Arquivo de entrada com o caso de teste reproduzível
└── README.md          # Documentação dos marcos do projeto
```

* **Dependências diretas internas (em `Main.java`):**
  * `Main.FlowEdge`: depende apenas de tipos primitivos (`int` e `long`).
  * `Main.FlowNetwork`: depende de `Main.FlowEdge` e `java.util.ArrayList`.
  * `Main.FordFulkerson`: depende de `Main.FlowNetwork`, `Main.FlowEdge` e `java.util.ArrayDeque`.

---

## 3. Código Integrado e Adaptado (`Main.java`)

```java
import java.io.*;
import java.util.*;

public class Main {

    // 1. Aresta de Fluxo (guarda capacidade, fluxo atual e calcula resíduo)
    static class FlowEdge {
        private final int v, w;
        private final long capacity;
        private long flow;

        public FlowEdge(int v, int w, long capacity) {
            this.v = v;
            this.w = w;
            this.capacity = capacity;
            this.flow = 0;
        }

        public int other(int vertex) {
            return (vertex == v) ? w : v;
        }

        public long residualCapacityTo(int vertex) {
            return (vertex == v) ? flow : (capacity - flow);
        }

        public void addResidualFlowTo(int vertex, long delta) {
            if (vertex == v) flow -= delta; // Aresta reversa (devolve fluxo)
            else             flow += delta; // Aresta direta (envia fluxo)
        }
    }

    // 2. Rede de Fluxo (grafo com listas de adjacência para arestas diretas e reversas)
    static class FlowNetwork {
        private final int V;
        private final List<FlowEdge>[] adj;

        @SuppressWarnings("unchecked")
        public FlowNetwork(int V) {
            this.V = V;
            adj = new ArrayList[V];
            for (int v = 0; v < V; v++) {
                adj[v] = new ArrayList<>();
            }
        }

        public void addEdge(FlowEdge e) {
            adj[e.v].add(e);
            adj[e.w].add(e); // Adiciona nos dois extremos para permitir o caminho reverso
        }

        public Iterable<FlowEdge> adj(int v) {
            return adj[v];
        }
    }

    // 3. Ford-Fulkerson com BFS (Edmonds-Karp)
    static class FordFulkerson {
        private boolean[] marked;
        private FlowEdge[] edgeTo;
        private long value;

        public FordFulkerson(FlowNetwork G, int s, int t) {
            value = 0;
            // Enquanto houver caminho aumentador de s até t na rede residual
            while (hasAugmentingPath(G, s, t)) {
                // 1. Encontra a capacidade gargalo (menor resíduo no caminho)
                long bottle = Long.MAX_VALUE;
                for (int v = t; v != s; v = edgeTo[v].other(v)) {
                    bottle = Math.min(bottle, edgeTo[v].residualCapacityTo(v));
                }

                // 2. Atualiza o fluxo ao longo do caminho
                for (int v = t; v != s; v = edgeTo[v].other(v)) {
                    edgeTo[v].addResidualFlowTo(v, bottle);
                }

                value += bottle;
            }
        }

        // Busca em Largura (BFS) para achar o menor caminho aumentador
        private boolean hasAugmentingPath(FlowNetwork G, int s, int t) {
            edgeTo = new FlowEdge[G.V];
            marked = new boolean[G.V];

            Queue<Integer> queue = new ArrayDeque<>();
            queue.add(s);
            marked[s] = true;

            while (!queue.isEmpty() && !marked[t]) {
                int v = queue.poll();
                for (FlowEdge e : G.adj(v)) {
                    int w = e.other(v);
                    if (e.residualCapacityTo(w) > 0 && !marked[w]) {
                        edgeTo[w] = e;
                        marked[w] = true;
                        queue.add(w);
                    }
                }
            }
            return marked[t];
        }

        public long value() {
            return value;
        }
    }

    // Leitura da entrada e execução
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());

        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());

        FlowNetwork G = new FlowNetwork(n + 1);

        for (int i = 0; i < m; i++) {
            st = new StringTokenizer(br.readLine());
            int a = Integer.parseInt(st.nextToken());
            int b = Integer.parseInt(st.nextToken());
            long c = Long.parseLong(st.nextToken());
            G.addEdge(new FlowEdge(a, b, c));
        }

        FordFulkerson maxflow = new FordFulkerson(G, 1, n);
        System.out.println(maxflow.value());
    }
}
```

---

## 4. Justificativa das Alterações Realizadas

| Componente | Implementação Original (`algs4`) | Adaptação em `Main.java` | Justificativa Técnica |
| :--- | :--- | :--- | :--- |
| **Empacotamento** | Classes separadas em `package algs4` | Classes internas estáticas em `Main.java` | Permite compilação e submissão em arquivo único no juiz online sem depender do `.jar` externo. |
| **Tipo de capacidade e fluxo** | `double` (com `FLOATING_POINT_EPSILON`) | `long` (inteiros de 64 bits) | As capacidades do problema são inteiras ($1 \le c \le 10^9$). Usar `long` evita erros de arredondamento, evita notação científica na impressão (ex: `6.0E9`) e suporta fluxos totais acima do limite de `int` ($2^{31}-1$). |
| **Estruturas auxiliares** | `algs4.Bag` e `algs4.Queue` | `java.util.ArrayList` e `java.util.ArrayDeque` | Substitui as estruturas proprietárias da `algs4` pelas coleções nativas de alta performance da API padrão do Java. |
| **Indexação dos vértices** | Baseada em `0` até `V - 1` | `new FlowNetwork(n + 1)` com `s = 1` e `t = n` | O enunciado numera os computadores de `1` a `n` (com servidor em `1` e destino em `n`). Alocar `n + 1` posições permite usar os índices diretamente sem subtrair `1` a cada leitura. |
| **Entrada e saída (I/O)** | `In` / `StdOut` com arquivos e logs detalhados | `BufferedReader` + `StringTokenizer` + `System.out.println` | Garante leitura rápida da entrada padrão (`stdin`) e imprime exclusivamente o inteiro correspondente ao fluxo máximo exigido pelo juiz. |
| **Remoção de métodos auxiliares** | `inCut()`, `edges()`, `toString()`, `check()` | Removidos | O problema solicita apenas o valor escalar do fluxo máximo, dispensando a extração do corte mínimo e verificações extras de asserção. |

---

## 5. Registro de Execução Reproduzível

### Pré-requisitos
* **Java Development Kit (JDK)** versão 11 ou superior instalada no sistema.

### Passo 1: Criar o arquivo de entrada (`input.txt`)
```text
4 5
1 2 3
2 4 2
1 3 4
3 4 5
4 1 3
```

### Passo 2: Compilar e executar via terminal
```bash
# Compilar o código-fonte
javac Main.java

# Executar redirecionando a entrada padrão
java Main < input.txt
```

### Saída Obtida (Determinística)
```text
6
```