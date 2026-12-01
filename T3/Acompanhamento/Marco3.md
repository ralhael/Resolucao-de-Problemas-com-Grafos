# Marco 3 — Rastreamento Manual (Fluxo Máximo com `algs4`)

Este documento apresenta o rastreamento manual passo a passo da resolução do problema **Download Speed** (Fluxo Máximo) utilizando a modelagem orientada a objetos e o algoritmo de **Ford-Fulkerson** com busca em largura (BFS — *Edmonds-Karp*), conforme a biblioteca `algs4` (Sedgewick & Wayne).

---

## Instância de Entrada Analisada (Exemplo do Problema)

* **Vértices ($n = 4$):** Computadores numerados de $1$ a $4$.
  * Fonte ($s$): Vértice `1` (Servidor).
  * Sumidouro ($t$): Vértice `4` (Computador de Kotivalo).
* **Arestas ($m = 5$):**
  1. $e_0: 1 \rightarrow 2$ (capacidade $3$)
  2. $e_1: 2 \rightarrow 4$ (capacidade $2$)
  3. $e_2: 1 \rightarrow 3$ (capacidade $4$)
  4. $e_3: 3 \rightarrow 4$ (capacidade $5$)
  5. $e_4: 4 \rightarrow 1$ (capacidade $3$)

---

## 1. Identificação das Estruturas de Dados e Estados Iniciais (`algs4`)

Na arquitetura da `algs4`, o problema é dividido em três classes principais:

### A. `FlowEdge` (Representação das Arestas)
Cada conexão é instanciada como um objeto `FlowEdge(v, w, capacity)` com o atributo mutável `flow` inicializado em `0.0`:
* $e_0$: `1 -> 2` (`0 / 3`)
* $e_1$: `2 -> 4` (`0 / 2`)
* $e_2$: `1 -> 3` (`0 / 4`)
* $e_3$: `3 -> 4` (`0 / 5`)
* $e_4$: `4 -> 1` (`0 / 3`)

### B. `FlowNetwork` (Lista de Adjacência Compartilhada)
Representada por um vetor de `Bag<FlowEdge>[] adj` de tamanho $V = 5$ (índices $0$ a $4$, utilizando $1 \dots 4$). Ao chamar `addEdge(e)`, a **mesma referência** do objeto `FlowEdge` é inserida tanto em `adj[v]` (aresta direta) quanto em `adj[w]` (aresta reversa na rede residual):
* `adj[1]` = $[e_0 (1\rightarrow 2), \; e_2 (1\rightarrow 3), \; e_4 (4\rightarrow 1)]$
* `adj[2]` = $[e_0 (1\rightarrow 2), \; e_1 (2\rightarrow 4)]$
* `adj[3]` = $[e_2 (1\rightarrow 3), \; e_3 (3\rightarrow 4)]$
* `adj[4]` = $[e_1 (2\rightarrow 4), \; e_3 (3\rightarrow 4), \; e_4 (4\rightarrow 1)]$

### C. `FordFulkerson` (Estado Inicial do Algoritmo)
Antes do início do laço principal (`while (hasAugmentingPath(G, 1, 4))`), os atributos de controle são inicializados:
* `value` $= 0$ (fluxo total acumulado)
* `marked[]` $= [\text{false}, \text{false}, \text{false}, \text{false}, \text{false}]$ (vértices visitados na BFS atual)
* `edgeTo[]` $= [\text{null}, \text{null}, \text{null}, \text{null}, \text{null}]$ (última aresta usada para alcançar cada vértice)

---

## 2. Rastreamento das Operações e Atualização das Estruturas

### Iteração 1: Busca do 1º Caminho Aumentador

#### 1. Execução da BFS (`hasAugmentingPath(G, 1, 4)`)
* **Inicialização:** `marked[1] = true`, `queue = [1]`.
* **Desenfileira `1`:**
  * Analisa $e_0 (1 \rightarrow 2)$: `residualCapacityTo(2)` $= 3 - 0 = 3 > 0$ e `!marked[2]`. Atualiza `edgeTo[2] = e_0`, `marked[2] = true`, `queue = [2]`.
  * Analisa $e_2 (1 \rightarrow 3)$: `residualCapacityTo(3)` $= 4 - 0 = 4 > 0$ e `!marked[3]`. Atualiza `edgeTo[3] = e_2`, `marked[3] = true`, `queue = [2, 3]`.
  * Analisa $e_4 (4 \rightarrow 1)$: Como $1$ é o destino (`w`) de $e_4$, a direção para $4$ (`v`) é uma **aresta reversa**. `residualCapacityTo(4)` $= \text{flow} = 0$. Ignorada (não há fluxo para desfazer).
* **Desenfileira `2`:**
  * Analisa $e_0 (1 \rightarrow 2)$: Vértice `1` já marcado.
  * Analisa $e_1 (2 \rightarrow 4)$: `residualCapacityTo(4)` $= 2 - 0 = 2 > 0$ e `!marked[4]`. Atualiza `edgeTo[4] = e_1`, `marked[4] = true`, `queue = [3, 4]`.
* **Condição de Parada da BFS:** O loop `while (!queue.isEmpty() && !marked[t])` encerra imediatamente pois `marked[4]` tornou-se `true`. Retorna `true`.

#### 2. Cálculo do Gargalo (`bottle`) e Atualização de Fluxo
Reconstruindo o caminho de $t=4$ até $s=1$ via `edgeTo[]`:
* Caminho encontrado: $1 \xrightarrow{e_0} 2 \xrightarrow{e_1} 4$.
* Capacidades residuais no caminho: $\min(e_0.\text{residualTo}(2), \; e_1.\text{residualTo}(4)) = \min(3, 2) \implies \text{bottle} = 2$.
* **Atualização das estruturas (`addResidualFlowTo`):**
  * $e_0 (1 \rightarrow 2)$: `flow` passa de `0` para `2` (`2 / 3`).
  * $e_1 (2 \rightarrow 4)$: `flow` passa de `0` para `2` (`2 / 2` — **aresta saturada**).
  * `value` $= 0 + 2 = 2$.

---

### Iteração 2: Busca do 2º Caminho Aumentador

#### 1. Execução da BFS (`hasAugmentingPath(G, 1, 4)`)
* Os vetores `marked[]` e `edgeTo[]` são reiniciados. `marked[1] = true`, `queue = [1]`.
* **Desenfileira `1`:**
  * Analisa $e_0 (1 \rightarrow 2)$: `residualCapacityTo(2)` $= 3 - 2 = 1 > 0$. Atualiza `edgeTo[2] = e_0`, `marked[2] = true`, `queue = [2]`.
  * Analisa $e_2 (1 \rightarrow 3)$: `residualCapacityTo(3)` $= 4 - 0 = 4 > 0$. Atualiza `edgeTo[3] = e_2`, `marked[3] = true`, `queue = [2, 3]`.
  * Analisa $e_4 (4 \rightarrow 1)$: `residualCapacityTo(4)` $= 0$. Ignorada.
* **Desenfileira `2`:**
  * Analisa $e_1 (2 \rightarrow 4)$: `residualCapacityTo(4)` $= 2 - 2 = 0$. **Bloqueada (aresta cheia)**.
* **Desenfileira `3`:**
  * Analisa $e_2 (1 \rightarrow 3)$: Vértice `1` já marcado.
  * Analisa $e_3 (3 \rightarrow 4)$: `residualCapacityTo(4)` $= 5 - 0 = 5 > 0$ e `!marked[4]`. Atualiza `edgeTo[4] = e_3`, `marked[4] = true`, `queue = [4]`.
* **Parada da BFS:** `marked[4] == true`. Retorna `true`.

#### 2. Cálculo do Gargalo (`bottle`) e Atualização de Fluxo
* Caminho encontrado: $1 \xrightarrow{e_2} 3 \xrightarrow{e_3} 4$.
* Capacidades residuais no caminho: $\min(e_2.\text{residualTo}(3), \; e_3.\text{residualTo}(4)) = \min(4, 5) \implies \text{bottle} = 4$.
* **Atualização das estruturas (`addResidualFlowTo`):**
  * $e_2 (1 \rightarrow 3)$: `flow` passa de `0` para `4` (`4 / 4` — **aresta saturada**).
  * $e_3 (3 \rightarrow 4)$: `flow` passa de `0` para `4` (`4 / 5`).
  * `value` $= 2 + 4 = 6$.

---

### Iteração 3: Verificação de Estagnação (Condição de Término)

#### 1. Execução da BFS (`hasAugmentingPath(G, 1, 4)`)
* `marked[1] = true`, `queue = [1]`.
* **Desenfileira `1`:**
  * $e_0 (1 \rightarrow 2)$: resíduo $= 3 - 2 = 1 > 0 \implies$ marca `2`, `queue = [2]`.
  * $e_2 (1 \rightarrow 3)$: resíduo $= 4 - 4 = 0 \implies$ bloqueada.
  * $e_4 (4 \rightarrow 1)$: resíduo reverso $= 0 \implies$ bloqueada.
* **Desenfileira `2`:**
  * $e_0 (1 \rightarrow 2)$: vértice `1` já marcado.
  * $e_1 (2 \rightarrow 4)$: resíduo $= 2 - 2 = 0 \implies$ bloqueada.
* **Parada da BFS:** A fila esvazia (`queue.isEmpty()`) sem alcançar o vértice `4` (`marked[4] == false`). Retorna `false`.

#### 2. Encerramento
O laço principal do `FordFulkerson` termina e retorna `value = 6`.

---

## 3. Justificativa das Decisões e do Resultado

1. **Por que a aresta $e_4 (4 \rightarrow 1)$ não contribuiu para o fluxo?**
   Embora exista uma conexão de capacidade $3$ saindo do computador de Kotivalo (`4`) para o servidor (`1`), enviar fluxo por ela formaria um ciclo sem ganho líquido em `4` (pela lei de conservação de fluxo, o que sai de `4` precisaria voltar para `4`). Na busca a partir de `1`, $e_4$ aparece apenas como aresta reversa, cujo resíduo é igual ao seu fluxo atual ($0$), sendo corretamente ignorada.
2. **Garantia de Otimalidade (Teorema Fluxo Máximo — Corte Mínimo):**
   Ao final da Iteração 3, o conjunto de vértices alcançáveis a partir da fonte na rede residual é $A = \{1, 2\}$ (onde `marked[v] == true`) e o conjunto complementar é $B = \{3, 4\}$.
   * As arestas que cruzam o corte de $A$ para $B$ são $e_1 (2 \rightarrow 4)$ e $e_2 (1 \rightarrow 3)$.
   * A capacidade desse corte mínimo é $c(e_1) + c(e_2) = 2 + 4 = 6$.
   * Como o fluxo total encontrado (`value = 6`) é exatamente igual à capacidade do corte mínimo ($6$), prova-se matematicamente que o fluxo é **ótimo** e nenhuma outra combinação de rotas pode superar a velocidade `6`.
3. **Escolha da BFS (Edmonds-Karp):**
   Usar fila na busca (`hasAugmentingPath`) garante que sempre escolhemos o caminho aumentador com o **menor número de arestas**, limitando o número de iterações a $O(V \cdot E)$ e evitando o pior caso pseudo-polinomial onde capacidades grandes ($c \le 10^9$) causariam milhões de incrementos unitários.

---

## 4. Explicação Individual de uma Etapa no Código (`algs4`)

Abaixo analisa-se detalhadamente a etapa crítica de **descoberta de vizinhos e verificação residual** dentro do método `hasAugmentingPath` da classe `FordFulkerson`:

```java
for (FlowEdge e : G.adj(v)) {
    int w = e.other(v);

    // Verifica se há capacidade residual de v para w e se w ainda não foi visitado
    if (e.residualCapacityTo(w) > 0 && !marked[w]) {
        edgeTo[w] = e;
        marked[w] = true;
        queue.enqueue(w);
    }
}
```

### Funcionamento Linha a Linha:
1. **`for (FlowEdge e : G.adj(v))`:** Itera sobre todas as arestas incidentes ao vértice atual `v`. Como `FlowNetwork.addEdge` insere a aresta nas listas de ambos os extremos, este laço enxerga tanto arestas que **saem** de `v` quanto arestas que **chegam** em `v`.
2. **`int w = e.other(v);`:** Como um objeto `FlowEdge` armazena internamente `this.v` (origem) e `this.w` (destino), o método `other(v)` abstrai a orientação da aresta e devolve o vértice vizinho oposto a `v`, seja a aresta direta ou reversa.
3. **`e.residualCapacityTo(w) > 0`:** Este método encapsula a regra da **rede residual**:
   * Se `w` for o destino original da aresta (`w == e.to()`), trata-se de uma **aresta direta**, e o método retorna `capacity - flow` (quanto de banda ainda está livre).
   * Se `w` for a origem original da aresta (`w == e.from()`), trata-se de uma **aresta reversa**, e o método retorna `flow` (quanto de fluxo já enviado pode ser cancelado/redirecionado).
   * A condição `> 0` garante que a BFS só atravesse conexões que ainda possuam margem de manobra.
4. **`!marked[w]` e atualização (`edgeTo[w] = e`):** Evita ciclos durante a busca em largura e registra em `edgeTo[w]` a referência exata do objeto `FlowEdge` usado para chegar em `w`, permitindo que, ao atingir `t`, o algoritmo percorra o caminho de volta (`v = edgeTo[v].other(v)`) para calcular o gargalo e atualizar o fluxo.