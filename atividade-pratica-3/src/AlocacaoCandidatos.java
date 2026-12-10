/*
 * Data última atualização: 10/12/2026
 * Implementa a classe AlocacaoCandidatos que resolve o problema de alocação máxima de candidatos às vagas com capacidades individuais e limites globais por departamento.
 */

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import utils.In;

public class AlocacaoCandidatos {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Uso: java AlocacaoCandidatos <caminho_entrada> <caminho_saida>");
            return;
        }

        String inputPath = args[0];
        String outputPath = args[1];

        AlocacaoCandidatos solver = new AlocacaoCandidatos(inputPath);
        solver.solve();
        solver.verify();
        solver.printVerificationReport();
        solver.saveOutput(outputPath);
    }

    // Construtor
    public AlocacaoCandidatos(String inputPath) {
        In in = new In(inputPath);
        if (!in.exists()) {
            throw new IllegalArgumentException("Arquivo de entrada não encontrado: " + inputPath);
        }

        this.numCandidates = in.readInt();
        this.numVacancies = in.readInt();
        this.numDepartments = in.readInt();
        int numAptitudes = in.readInt();

        // Leitura dos limites globais por departamento
        this.departmentLimits = new int[numDepartments];
        for (int i = 0; i < numDepartments; i++) {
            int d = in.readInt();
            int limit = in.readInt();
            departmentLimits[d] = limit;
        }

        // Leitura das vagas, departamentos e capacidades
        this.vacancyDepartments = new int[numVacancies];
        this.vacancyCapacities = new int[numVacancies];
        for (int i = 0; i < numVacancies; i++) {
            int v = in.readInt();
            int d = in.readInt();
            int cap = in.readInt();
            vacancyDepartments[v] = d;
            vacancyCapacities[v] = cap;
        }

        // Leitura dos pares (c, v)
        this.aptitudes = new ArrayList<>(numCandidates);
        for (int c = 0; c < numCandidates; c++) {
            aptitudes.add(new HashSet<>());
        }
        for (int i = 0; i < numAptitudes; i++) {
            int c = in.readInt();
            int v = in.readInt();
            aptitudes.get(c).add(v);
        }

        int totalVertices = 2 + numCandidates + numVacancies + numDepartments;
        this.source = 0;
        this.sink = totalVertices - 1;
        this.network = new Graph(totalVertices);
        this.capacity = new int[totalVertices][totalVertices];

        buildNetwork();
    }

    // Retorna o índice do vértice correspondente ao candidato c
    private int candidateVertex(int c) {
        return 1 + c;
    }

    // Retorna o índice do vértice correspondente à vaga v
    private int vacancyVertex(int v) {
        return 1 + numCandidates + v;
    }

    // Retorna o índice do vértice correspondente ao departamento d
    private int departmentVertex(int d) {
        return 1 + numCandidates + numVacancies + d;
    }

    // Adiciona uma aresta direcionada u -> v na rede com capacidade cap
    private void addDirectedEdge(int u, int v, int cap) {
        network.addEdge(u, v);
        capacity[u][v] += cap;
    }

    // Constrói as camadas de arestas e capacidades da rede de fluxo
    private void buildNetwork() {
        // s -> candidato e candidato -> vaga apta 
        for (int c = 0; c < numCandidates; c++) {
            addDirectedEdge(source, candidateVertex(c), 1);
            for (int v : aptitudes.get(c)) {
                addDirectedEdge(candidateVertex(c), vacancyVertex(v), 1);
            }
        }

        // vaga -> departamento
        for (int v = 0; v < numVacancies; v++) {
            int d = vacancyDepartments[v];
            addDirectedEdge(vacancyVertex(v), departmentVertex(d), vacancyCapacities[v]);
        }

        // departamento -> t
        for (int d = 0; d < numDepartments; d++) {
            addDirectedEdge(departmentVertex(d), sink, departmentLimits[d]);
        }
    }

    // Executa o algoritmo de Ford-Fulkerson e recupera as alocações a partir do fluxo final
    public void solve() {
        this.fordFulkerson = new FordFulkerson(network, capacity, source, sink);
        this.maxFlow = fordFulkerson.value();
        this.candidateAllocation = new int[numCandidates];

        for (int c = 0; c < numCandidates; c++) {
            candidateAllocation[c] = -1;
            int cVertex = candidateVertex(c);
            for (int v : aptitudes.get(c)) {
                if (fordFulkerson.flow(cVertex, vacancyVertex(v)) > 0) {
                    if (candidateAllocation[c] != -1) {
                        throw new IllegalStateException("Candidato " + c + " alocado em mais de uma vaga.");
                    }
                    candidateAllocation[c] = v;
                }
            }
        }
    }

    // Valida todas as restrições do problema sobre a solução obtida
    public void verify() {
        int[] vacCount = new int[numVacancies];
        int[] depCount = new int[numDepartments];
        int totalAllocated = 0;

        for (int c = 0; c < numCandidates; c++) {
            int v = candidateAllocation[c];
            if (v != -1) {
                if (!aptitudes.get(c).contains(v)) {
                    throw new IllegalStateException("Candidato " + c + " não está apto à vaga " + v + ".");
                }
                vacCount[v]++;
                depCount[vacancyDepartments[v]]++;
                totalAllocated++;
            }
        }

        if (totalAllocated != maxFlow) {
            throw new IllegalStateException(
                "Total de alocações (" + totalAllocated + ") difere do fluxo máximo (" + maxFlow + ").");
        }

        for (int v = 0; v < numVacancies; v++) {
            int flowVacancy = fordFulkerson.flow(vacancyVertex(v), departmentVertex(vacancyDepartments[v]));
            if (vacCount[v] != flowVacancy) {
                throw new IllegalStateException("Divergência no fluxo da vaga " + v + ".");
            }
            if (vacCount[v] > vacancyCapacities[v]) {
                throw new IllegalStateException("Vaga " + v + " excedeu sua capacidade.");
            }
        }

        for (int d = 0; d < numDepartments; d++) {
            int flowDept = fordFulkerson.flow(departmentVertex(d), sink);
            if (depCount[d] != flowDept) {
                throw new IllegalStateException("Divergência no fluxo do departamento " + d + ".");
            }
            if (depCount[d] > departmentLimits[d]) {
                throw new IllegalStateException("Departamento " + d + " excedeu seu limite global.");
            }
        }
    }

    public void printVerificationReport() {
        System.out.println("Fluxo máximo (candidatos alocados): " + maxFlow);
        System.out.println("\nAlocação por vaga:");
        for (int v = 0; v < numVacancies; v++) {
            int flowVacancy = fordFulkerson.flow(vacancyVertex(v), departmentVertex(vacancyDepartments[v]));
            System.out.printf("  Vaga %2d (Depto %d): %d / %d%n",
                v, vacancyDepartments[v], flowVacancy, vacancyCapacities[v]);
        }

        System.out.println("\nAlocação por departamento:");
        for (int d = 0; d < numDepartments; d++) {
            int flowDept = fordFulkerson.flow(departmentVertex(d), sink);
            System.out.printf("  Departamento %d: %d / %d%n",
                d, flowDept, departmentLimits[d]);
        }
        System.out.println("\nTodas as restrições verificadas com sucesso.");
    }

    public void saveOutput(String outputPath) {
        try (PrintWriter writer = new PrintWriter(outputPath)) {
            writer.println(maxFlow);
            for (int c = 0; c < numCandidates; c++) {
                if (candidateAllocation[c] != -1) {
                    writer.println(c + " " + candidateAllocation[c]);
                }
            }
            writer.println("DEPARTAMENTOS");
            for (int d = 0; d < numDepartments; d++) {
                writer.println(d + " " + fordFulkerson.flow(departmentVertex(d), sink));
            }
            System.out.println("Saída salva em: " + outputPath);
        } catch (IOException e) {
            System.err.println("Erro ao salvar o arquivo: " + e.getMessage());
        }
    }

    private final int numCandidates;          
    private final int numVacancies;           
    private final int numDepartments;         

    private final int[] departmentLimits;     // limite global de contratações de cada departamento
    private final int[] vacancyDepartments;   // departamento ao qual cada vaga pertence
    private final int[] vacancyCapacities;    // capacidade individual de cada vaga
    private final List<Set<Integer>> aptitudes; // conjunto de vagas aptas para cada candidato

    private final Graph network;              
    private final int[][] capacity;           // capacidades das arestas direcionadas
    private final int source;                 // índice do vértice fonte
    private final int sink;                   // índice do vértice de saída

    private FordFulkerson fordFulkerson;     
    private int maxFlow;                      
    private int[] candidateAllocation;        // vaga alocada (-1 se não alocado)
}
