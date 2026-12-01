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