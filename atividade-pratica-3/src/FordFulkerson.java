/*
 * Data última atualização: 10/12/2026
 * Implementa a classe FordFulkerson que computa o fluxo máximo entre uma fonte s e um sumidouro t em um grafo.
 * Utiliza busca em largura (BFS) no grafo residual para encontrar caminhos aumentantes sobre a estrutura Graph e matrizes de capacidade e fluxo.
 */

import java.util.LinkedList;
import java.util.Queue;

public class FordFulkerson {
    // Construtor: computa o fluxo máximo em G com capacidades dadas da fonte s ao vértice de saída t
    public FordFulkerson(Graph G, int[][] capacity, int s, int t) {
        if (G == null || capacity == null) {
            throw new IllegalArgumentException("O grafo e a matriz de capacidades não podem ser nulos.");
        }
        this.V = G.V();
        validateVertex(s);
        validateVertex(t);
        if (s == t) {
            throw new IllegalArgumentException("A fonte e o sumidouro devem ser vértices distintos.");
        }

        this.capacity = capacity;
        this.flow = new int[V][V];
        this.value = 0;

        // Enquanto houver caminho aumentantador no grafo residual, envia o gargalo ao longo do caminho
        while (hasAugmentingPath(G, s, t)) {
            int bottle = Integer.MAX_VALUE;
            for (int v = t; v != s; v = parent[v]) {
                int u = parent[v];
                bottle = Math.min(bottle, capacity[u][v] - flow[u][v]);
            }

            // Atualiza o fluxo nas arestas diretas e reversas
            for (int v = t; v != s; v = parent[v]) {
                int u = parent[v];
                flow[u][v] += bottle;
                flow[v][u] -= bottle;
            }

            value += bottle;
        }
    }

    // Retorna o valor do fluxo máximo encontrado
    public int value() {
        return value;
    }

    // Retorna o fluxo enviado na aresta direcionada u -> v
    public int flow(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        return flow[u][v];
    }

    // Retorna true se o vértice v é alcançável a partir da fonte no grafo residual final
    public boolean inCut(int v) {
        validateVertex(v);
        return marked[v];
    }

    // Busca um caminho aumentante de s até t no grafo residual utilizando BFS
    private boolean hasAugmentingPath(Graph G, int s, int t) {
        parent = new int[V];
        marked = new boolean[V];
        for (int i = 0; i < V; i++) {
            parent[i] = -1;
        }

        Queue<Integer> queue = new LinkedList<>();
        queue.add(s);
        marked[s] = true;

        while (!queue.isEmpty() && !marked[t]) {
            int u = queue.poll();

            for (int v : G.adj(u)) {
                int residual = capacity[u][v] - flow[u][v];
                // Se v ainda não foi visitado e há capacidade residual positiva, adiciona v à fila
                if (!marked[v] && residual > 0) {
                    parent[v] = u;
                    marked[v] = true;
                    queue.add(v);
                }
            }
        }

        return marked[t];
    }

    // Valida se o índice do vértice está dentro do intervalo [0, V-1]
    private void validateVertex(int v) {
        if (v < 0 || v >= V) {
            throw new IllegalArgumentException("Vértice " + v + " fora do intervalo [0, " + (V - 1) + "].");
        }
    }

    private final int V;            // número de vértices do grafo
    private final int[][] capacity; // matriz de capacidades das arestas direcionadas
    private final int[][] flow;     // matriz de fluxo atual nas arestas
    private boolean[] marked;       // marked[v] = true se existe caminho s->v no grafo residual
    private int[] parent;           // parent[v] = vértice anterior no caminho aumentante s->v
    private int value;              // valor do fluxo máximo encontrado
}
