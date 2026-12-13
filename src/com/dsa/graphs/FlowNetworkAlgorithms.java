package com.dsa.graphs;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;
import java.util.Scanner;

/**
 * Pure-Java Maximum Flow Network Algorithms: Ford-Fulkerson (DFS),
 * Edmonds-Karp (BFS shortest augmenting path), and Dinic's Algorithm
 * (level graph + blocking flow with current-arc optimization).
 * Includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public final class FlowNetworkAlgorithms {

    private static final String SOURCE_PATH = "src/com/dsa/graphs/FlowNetworkAlgorithms.java";

    private FlowNetworkAlgorithms() {
    }

    /**
     * Computes Maximum Flow from {@code source} to {@code sink} using Ford-Fulkerson
     * with DFS augmenting paths on a cloned residual matrix.
     *
     * <p>Time Complexity: O(E * maxFlow), Space Complexity: O(V^2)
     *
     * @param capacity {@code V x V} non-negative capacity matrix
     * @param source   source vertex
     * @param sink     sink vertex
     * @return maximum flow value
     */
    public static int fordFulkerson(int[][] capacity, int source, int sink) {
        validateFlowInput(capacity, source, sink);
        int v = capacity.length;
        int[][] residual = cloneMatrix(capacity);
        int maxFlow = 0;
        boolean[] visited = new boolean[v];

        while (true) {
            Arrays.fill(visited, false);
            int pushed = dfsAugment(residual, source, sink, Integer.MAX_VALUE, visited);
            if (pushed == 0) {
                break;
            }
            maxFlow += pushed;
        }
        return maxFlow;
    }

    private static int dfsAugment(int[][] residual, int u, int sink, int flow, boolean[] visited) {
        if (u == sink) {
            return flow;
        }
        visited[u] = true;
        for (int v = 0; v < residual.length; v++) {
            if (!visited[v] && residual[u][v] > 0) {
                int bottleneck = Math.min(flow, residual[u][v]);
                int pushed = dfsAugment(residual, v, sink, bottleneck, visited);
                if (pushed > 0) {
                    residual[u][v] -= pushed;
                    residual[v][u] += pushed;
                    return pushed;
                }
            }
        }
        return 0;
    }

    /**
     * Computes Maximum Flow from {@code source} to {@code sink} using Edmonds-Karp
     * (BFS to always select the shortest augmenting path).
     *
     * <p>Time Complexity: O(V * E^2), Space Complexity: O(V^2)
     *
     * @param capacity {@code V x V} non-negative capacity matrix
     * @param source   source vertex
     * @param sink     sink vertex
     * @return maximum flow value
     */
    public static int edmondsKarp(int[][] capacity, int source, int sink) {
        validateFlowInput(capacity, source, sink);
        int v = capacity.length;
        int[][] residual = cloneMatrix(capacity);
        int[] parent = new int[v];
        int maxFlow = 0;

        int bottleneck;
        while ((bottleneck = bfsAugment(residual, source, sink, parent)) > 0) {
            maxFlow += bottleneck;
            int curr = sink;
            while (curr != source) {
                int prev = parent[curr];
                residual[prev][curr] -= bottleneck;
                residual[curr][prev] += bottleneck;
                curr = prev;
            }
        }
        return maxFlow;
    }

    private static int bfsAugment(int[][] residual, int source, int sink, int[] parent) {
        Arrays.fill(parent, -1);
        parent[source] = -2;
        Queue<int[]> queue = new ArrayDeque<>();
        queue.offer(new int[]{source, Integer.MAX_VALUE});

        while (!queue.isEmpty()) {
            int[] item = queue.poll();
            int u = item[0];
            int flow = item[1];

            for (int v = 0; v < residual.length; v++) {
                if (parent[v] == -1 && residual[u][v] > 0) {
                    parent[v] = u;
                    int nextFlow = Math.min(flow, residual[u][v]);
                    if (v == sink) {
                        return nextFlow;
                    }
                    queue.offer(new int[]{v, nextFlow});
                }
            }
        }
        return 0;
    }

    /**
     * Computes Maximum Flow from {@code source} to {@code sink} using Dinic's algorithm
     * (BFS level graph + DFS blocking flow with current-arc optimization).
     *
     * <p>Time Complexity: O(V^2 * E), Space Complexity: O(V^2)
     *
     * @param capacity {@code V x V} non-negative capacity matrix
     * @param source   source vertex
     * @param sink     sink vertex
     * @return maximum flow value
     */
    public static int dinicMaxFlow(int[][] capacity, int source, int sink) {
        validateFlowInput(capacity, source, sink);
        int v = capacity.length;
        int[][] residual = cloneMatrix(capacity);
        int[] level = new int[v];
        int maxFlow = 0;

        while (bfsLevelGraph(residual, source, sink, level)) {
            int[] nextEdge = new int[v];
            int pushed;
            while ((pushed = dfsBlockingFlow(residual, source, sink, Integer.MAX_VALUE, level, nextEdge)) > 0) {
                maxFlow += pushed;
            }
        }
        return maxFlow;
    }

    private static boolean bfsLevelGraph(int[][] residual, int source, int sink, int[] level) {
        Arrays.fill(level, -1);
        level[source] = 0;
        Queue<Integer> queue = new ArrayDeque<>();
        queue.offer(source);

        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (int v = 0; v < residual.length; v++) {
                if (level[v] == -1 && residual[u][v] > 0) {
                    level[v] = level[u] + 1;
                    queue.offer(v);
                }
            }
        }
        return level[sink] != -1;
    }

    private static int dfsBlockingFlow(
            int[][] residual, int u, int sink, int flow, int[] level, int[] nextEdge) {
        if (flow == 0 || u == sink) {
            return flow;
        }
        int vCount = residual.length;
        for (; nextEdge[u] < vCount; nextEdge[u]++) {
            int v = nextEdge[u];
            if (level[v] == level[u] + 1 && residual[u][v] > 0) {
                int pushed = dfsBlockingFlow(residual, v, sink, Math.min(flow, residual[u][v]), level, nextEdge);
                if (pushed > 0) {
                    residual[u][v] -= pushed;
                    residual[v][u] += pushed;
                    return pushed;
                }
            }
        }
        return 0;
    }

    private static void validateFlowInput(int[][] capacity, int source, int sink) {
        if (capacity == null || capacity.length == 0) {
            throw new IllegalArgumentException("Capacity matrix cannot be null or empty.");
        }
        int v = capacity.length;
        for (int i = 0; i < v; i++) {
            if (capacity[i] == null || capacity[i].length != v) {
                throw new IllegalArgumentException("Capacity matrix must be square (" + v + "x" + v + ").");
            }
            for (int j = 0; j < v; j++) {
                if (capacity[i][j] < 0) {
                    throw new IllegalArgumentException("Capacities must be non-negative (found " + capacity[i][j] + ").");
                }
            }
        }
        if (source < 0 || source >= v || sink < 0 || sink >= v) {
            throw new IndexOutOfBoundsException("Source/sink vertex out of bounds [0, " + (v - 1) + "].");
        }
        if (source == sink) {
            throw new IllegalArgumentException("Source and sink must be distinct.");
        }
    }

    private static int[][] cloneMatrix(int[][] matrix) {
        int v = matrix.length;
        int[][] copy = new int[v][v];
        for (int i = 0; i < v; i++) {
            for (int j = 0; j < v; j++) {
                copy[i][j] = matrix[i][j];
            }
        }
        return copy;
    }

    private static void displayCapacityMatrix(int[][] cap) {
        int v = cap.length;
        System.out.print("       ");
        for (int j = 0; j < v; j++) {
            System.out.printf("%4d", j);
        }
        System.out.println();
        System.out.println("       " + "----".repeat(v));
        for (int i = 0; i < v; i++) {
            System.out.printf("  %2d | ", i);
            for (int j = 0; j < v; j++) {
                System.out.printf("%4d", cap[i][j]);
            }
            System.out.println();
        }
    }

    /**
     * Interactive CLI sub-menu for {@link FlowNetworkAlgorithms} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("FLOW NETWORKS — MAX FLOW (com.dsa.graphs)");
            System.out.println("   1. Ford-Fulkerson Algorithm (DFS Augmenting Paths)");
            System.out.println("   2. Edmonds-Karp Algorithm (BFS Shortest Augmenting Paths)");
            System.out.println("   3. Dinic's Algorithm (Level Graph + Blocking Flow)");
            System.out.println("   4. Run Full Quick Demo (CLRS 6-Vertex Network, maxFlow=23)");
            System.out.println("   5. View Full FlowNetworkAlgorithms.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 5);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = runSingle(scanner, "Ford-Fulkerson", "fordFulkerson", 1);
                    case 2 -> shouldPause = runSingle(scanner, "Edmonds-Karp", "edmondsKarp", 2);
                    case 3 -> shouldPause = runSingle(scanner, "Dinic's Algorithm", "dinicMaxFlow", 3);
                    case 4 -> runFullQuickDemo();
                    case 5 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalArgumentException | IndexOutOfBoundsException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static boolean runSingle(Scanner scanner, String title, String methodName, int algo) {
        MenuPrinter.printSubHeader(title);
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, methodName);
            return true;
        }
        int[][] cap;
        int src;
        int sink;
        if (mode == 1) {
            cap = createClrsNetwork();
            src = 0;
            sink = 5;
        } else {
            int v = InputHelper.readIntInRange(scanner, "Enter vertices (2..20): ", 2, 20);
            int e = InputHelper.readIntInRange(scanner, "Enter directed edges (0..100): ", 0, 100);
            cap = new int[v][v];
            for (int i = 0; i < e; i++) {
                int[] vals = InputHelper.readIntArray(scanner, "Edge " + (i + 1) + " (u v capacity): ");
                if (vals.length < 3) {
                    i--;
                    continue;
                }
                cap[vals[0]][vals[1]] = vals[2];
            }
            src = InputHelper.readInt(scanner, "Enter source vertex: ");
            sink = InputHelper.readInt(scanner, "Enter sink vertex: ");
        }

        displayCapacityMatrix(cap);
        int flow = switch (algo) {
            case 1 -> fordFulkerson(cap, src, sink);
            case 2 -> edmondsKarp(cap, src, sink);
            default -> dinicMaxFlow(cap, src, sink);
        };
        System.out.println("  " + title + " Max Flow (" + src + " -> " + sink + ") = " + flow);
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: CLRS 6-Vertex Flow Network");
        int[][] cap = createClrsNetwork();
        displayCapacityMatrix(cap);
        int ff = fordFulkerson(cap, 0, 5);
        int ek = edmondsKarp(cap, 0, 5);
        int dinic = dinicMaxFlow(cap, 0, 5);
        System.out.println("\n  Ford-Fulkerson (0 -> 5): " + ff);
        System.out.println("  Edmonds-Karp   (0 -> 5): " + ek);
        System.out.println("  Dinic's        (0 -> 5): " + dinic);
        System.out.println("  All Match (Expected 23)? " + (ff == 23 && ek == 23 && dinic == 23));
    }

    private static int[][] createClrsNetwork() {
        return new int[][]{
                {0, 16, 13, 0, 0, 0},
                {0, 0, 10, 12, 0, 0},
                {0, 4, 0, 0, 14, 0},
                {0, 0, 9, 0, 0, 20},
                {0, 0, 0, 7, 0, 4},
                {0, 0, 0, 0, 0, 0}
        };
    }
}
