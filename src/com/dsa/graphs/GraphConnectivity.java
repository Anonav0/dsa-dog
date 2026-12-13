package com.dsa.graphs;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;
import com.dsa.graphs.AdjacencyListGraph.Edge;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

/**
 * Pure-Java Graph Connectivity & Pathfinding Algorithms:
 * Reachability, All Simple Paths, Articulation Points, Bridges, Hamiltonian Path/Cycle,
 * Eulerian Path/Cycle (Hierholzer's), Number of Islands, and Warshall's Transitive Closure.
 * Includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public final class GraphConnectivity {

    private static final String SOURCE_PATH = "src/com/dsa/graphs/GraphConnectivity.java";
    private static final int MAX_SIMPLE_PATHS = 1000;

    private GraphConnectivity() {
    }

    /**
     * Checks whether {@code dest} is reachable from {@code src} using BFS.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph target graph
     * @param src   source vertex
     * @param dest  destination vertex
     * @return {@code true} if a path exists from {@code src} to {@code dest}
     */
    public static boolean isConnected(AdjacencyListGraph graph, int src, int dest) {
        validateVertex(graph, src);
        validateVertex(graph, dest);
        if (src == dest) {
            return true;
        }
        boolean[] visited = new boolean[graph.getVertices()];
        Queue<Integer> queue = new ArrayDeque<>();
        visited[src] = true;
        queue.offer(src);

        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (Edge e : graph.getNeighbors(u)) {
                if (e.to == dest) {
                    return true;
                }
                if (!visited[e.to]) {
                    visited[e.to] = true;
                    queue.offer(e.to);
                }
            }
        }
        return false;
    }

    /**
     * Finds all simple paths from {@code src} to {@code dest} via DFS backtracking.
     * Capped at {@value #MAX_SIMPLE_PATHS} paths to prevent memory blowup on dense graphs.
     *
     * <p>Time Complexity: O(V!) worst-case, Space Complexity: O(V) recursion depth
     *
     * @param graph target graph
     * @param src   source vertex
     * @param dest  destination vertex
     * @return list of simple paths
     */
    public static List<List<Integer>> findAllPaths(AdjacencyListGraph graph, int src, int dest) {
        validateVertex(graph, src);
        validateVertex(graph, dest);
        List<List<Integer>> paths = new ArrayList<>();
        boolean[] visited = new boolean[graph.getVertices()];
        List<Integer> current = new ArrayList<>();
        current.add(src);
        visited[src] = true;
        allPathsDfs(graph, src, dest, visited, current, paths);
        return paths;
    }

    private static void allPathsDfs(
            AdjacencyListGraph graph, int u, int dest,
            boolean[] visited, List<Integer> current, List<List<Integer>> paths) {
        if (paths.size() >= MAX_SIMPLE_PATHS) {
            return;
        }
        if (u == dest) {
            paths.add(new ArrayList<>(current));
            return;
        }
        for (Edge e : graph.getNeighbors(u)) {
            if (!visited[e.to]) {
                visited[e.to] = true;
                current.add(e.to);
                allPathsDfs(graph, e.to, dest, visited, current, paths);
                current.remove(current.size() - 1);
                visited[e.to] = false;
            }
        }
    }

    /**
     * Finds all Articulation Points (cut vertices) in an undirected graph using Tarjan's algorithm.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph undirected graph
     * @return sorted list of articulation point vertex IDs
     * @throws IllegalArgumentException if {@code graph} is null or directed
     */
    public static List<Integer> findArticulationPoints(AdjacencyListGraph graph) {
        validateUndirected(graph, "findArticulationPoints");
        int v = graph.getVertices();
        int[] disc = new int[v];
        int[] low = new int[v];
        int[] parent = new int[v];
        boolean[] visited = new boolean[v];
        boolean[] isAp = new boolean[v];
        Arrays.fill(parent, -1);
        int[] timer = {0};

        for (int i = 0; i < v; i++) {
            if (!visited[i]) {
                apDfs(graph, i, visited, disc, low, parent, isAp, timer);
            }
        }

        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < v; i++) {
            if (isAp[i]) {
                result.add(i);
            }
        }
        return result;
    }

    private static void apDfs(
            AdjacencyListGraph graph, int u, boolean[] visited,
            int[] disc, int[] low, int[] parent, boolean[] isAp, int[] timer) {
        visited[u] = true;
        disc[u] = low[u] = ++timer[0];
        int children = 0;

        for (Edge e : graph.getNeighbors(u)) {
            int v = e.to;
            if (!visited[v]) {
                children++;
                parent[v] = u;
                apDfs(graph, v, visited, disc, low, parent, isAp, timer);
                low[u] = Math.min(low[u], low[v]);

                if (parent[u] == -1 && children > 1) {
                    isAp[u] = true;
                }
                if (parent[u] != -1 && low[v] >= disc[u]) {
                    isAp[u] = true;
                }
            } else if (v != parent[u]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
    }

    /**
     * Finds all Bridges (cut edges) in an undirected graph using Tarjan's algorithm.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph undirected graph
     * @return list of {@code int[]{u, v}} bridge edges
     * @throws IllegalArgumentException if {@code graph} is null or directed
     */
    public static List<int[]> findBridges(AdjacencyListGraph graph) {
        validateUndirected(graph, "findBridges");
        int v = graph.getVertices();
        int[] disc = new int[v];
        int[] low = new int[v];
        int[] parent = new int[v];
        boolean[] visited = new boolean[v];
        Arrays.fill(parent, -1);
        int[] timer = {0};
        List<int[]> bridges = new ArrayList<>();

        for (int i = 0; i < v; i++) {
            if (!visited[i]) {
                bridgeDfs(graph, i, visited, disc, low, parent, bridges, timer);
            }
        }
        return bridges;
    }

    private static void bridgeDfs(
            AdjacencyListGraph graph, int u, boolean[] visited,
            int[] disc, int[] low, int[] parent, List<int[]> bridges, int[] timer) {
        visited[u] = true;
        disc[u] = low[u] = ++timer[0];

        for (Edge e : graph.getNeighbors(u)) {
            int v = e.to;
            if (!visited[v]) {
                parent[v] = u;
                bridgeDfs(graph, v, visited, disc, low, parent, bridges, timer);
                low[u] = Math.min(low[u], low[v]);
                if (low[v] > disc[u]) {
                    bridges.add(new int[]{u, v});
                }
            } else if (v != parent[u]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
    }

    /**
     * Searches for a Hamiltonian Path visiting every vertex exactly once.
     *
     * <p>Time Complexity: O(V!) worst-case, Space Complexity: O(V)
     *
     * @param graph target graph
     * @return vertex sequence of a Hamiltonian Path, or empty list if none exists
     */
    public static List<Integer> findHamiltonianPath(AdjacencyListGraph graph) {
        validateGraph(graph);
        int v = graph.getVertices();
        boolean[] visited = new boolean[v];
        List<Integer> path = new ArrayList<>();

        for (int start = 0; start < v; start++) {
            Arrays.fill(visited, false);
            path.clear();
            visited[start] = true;
            path.add(start);
            if (hamiltonianPathDfs(graph, start, v, visited, path)) {
                return path;
            }
        }
        return new ArrayList<>();
    }

    private static boolean hamiltonianPathDfs(
            AdjacencyListGraph graph, int u, int vCount, boolean[] visited, List<Integer> path) {
        if (path.size() == vCount) {
            return true;
        }
        for (Edge e : graph.getNeighbors(u)) {
            if (!visited[e.to]) {
                visited[e.to] = true;
                path.add(e.to);
                if (hamiltonianPathDfs(graph, e.to, vCount, visited, path)) {
                    return true;
                }
                path.remove(path.size() - 1);
                visited[e.to] = false;
            }
        }
        return false;
    }

    /**
     * Searches for a Hamiltonian Cycle visiting every vertex exactly once and returning to start.
     *
     * <p>Time Complexity: O(V!) worst-case, Space Complexity: O(V)
     *
     * @param graph target graph
     * @return cycle vertex sequence (including start vertex at both ends), or empty list if none
     */
    public static List<Integer> findHamiltonianCycle(AdjacencyListGraph graph) {
        validateGraph(graph);
        int v = graph.getVertices();
        boolean[] visited = new boolean[v];
        List<Integer> path = new ArrayList<>();
        visited[0] = true;
        path.add(0);

        if (hamiltonianCycleDfs(graph, 0, v, visited, path)) {
            path.add(0);
            return path;
        }
        return new ArrayList<>();
    }

    private static boolean hamiltonianCycleDfs(
            AdjacencyListGraph graph, int u, int vCount, boolean[] visited, List<Integer> path) {
        if (path.size() == vCount) {
            return graph.hasEdge(u, 0);
        }
        for (Edge e : graph.getNeighbors(u)) {
            if (!visited[e.to]) {
                visited[e.to] = true;
                path.add(e.to);
                if (hamiltonianCycleDfs(graph, e.to, vCount, visited, path)) {
                    return true;
                }
                path.remove(path.size() - 1);
                visited[e.to] = false;
            }
        }
        return false;
    }

    /**
     * Finds an Eulerian Path using degree/connectivity checks and Hierholzer's algorithm.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V + E)
     *
     * @param graph target graph (directed or undirected)
     * @return Eulerian path vertex trail, or empty list if none exists
     */
    public static List<Integer> findEulerianPath(AdjacencyListGraph graph) {
        return findEulerian(graph, false);
    }

    /**
     * Finds an Eulerian Cycle using degree/connectivity checks and Hierholzer's algorithm.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V + E)
     *
     * @param graph target graph (directed or undirected)
     * @return Eulerian cycle vertex trail, or empty list if none exists
     */
    public static List<Integer> findEulerianCycle(AdjacencyListGraph graph) {
        return findEulerian(graph, true);
    }

    private static List<Integer> findEulerian(AdjacencyListGraph graph, boolean requireCycle) {
        validateGraph(graph);
        int v = graph.getVertices();
        int[] inDeg = new int[v];
        int[] outDeg = new int[v];
        int totalEdges = 0;

        for (int u = 0; u < v; u++) {
            for (Edge e : graph.getNeighbors(u)) {
                outDeg[u]++;
                inDeg[e.to]++;
                totalEdges++;
            }
        }
        if (totalEdges == 0) {
            return new ArrayList<>();
        }
        if (!areNonIsolatedVerticesConnected(graph, inDeg, outDeg)) {
            return new ArrayList<>();
        }

        int startVertex = -1;
        if (!graph.isDirected()) {
            int oddCount = 0;
            for (int i = 0; i < v; i++) {
                if (outDeg[i] > 0 && startVertex == -1) {
                    startVertex = i;
                }
                if (outDeg[i] % 2 != 0) {
                    oddCount++;
                    startVertex = i;
                }
            }
            if (requireCycle && oddCount != 0) {
                return new ArrayList<>();
            }
            if (!requireCycle && oddCount != 0 && oddCount != 2) {
                return new ArrayList<>();
            }
        } else {
            int startNodes = 0;
            int endNodes = 0;
            for (int i = 0; i < v; i++) {
                if ((outDeg[i] > 0 || inDeg[i] > 0) && startVertex == -1) {
                    startVertex = i;
                }
                int diff = outDeg[i] - inDeg[i];
                if (diff == 1) {
                    startNodes++;
                    startVertex = i;
                } else if (diff == -1) {
                    endNodes++;
                } else if (diff != 0) {
                    return new ArrayList<>();
                }
            }
            if (requireCycle && (startNodes != 0 || endNodes != 0)) {
                return new ArrayList<>();
            }
            if (!requireCycle && !((startNodes == 0 && endNodes == 0) || (startNodes == 1 && endNodes == 1))) {
                return new ArrayList<>();
            }
        }

        List<List<Integer>> mutableAdj = new ArrayList<>(v);
        for (int u = 0; u < v; u++) {
            List<Integer> neighbors = new ArrayList<>();
            for (Edge e : graph.getNeighbors(u)) {
                neighbors.add(e.to);
            }
            mutableAdj.add(neighbors);
        }

        Deque<Integer> stack = new ArrayDeque<>();
        List<Integer> trail = new ArrayList<>();
        stack.push(startVertex);

        while (!stack.isEmpty()) {
            int u = stack.peek();
            List<Integer> list = mutableAdj.get(u);
            if (!list.isEmpty()) {
                int next = list.remove(list.size() - 1);
                if (!graph.isDirected() && u != next) {
                    mutableAdj.get(next).remove(Integer.valueOf(u));
                }
                stack.push(next);
            } else {
                trail.add(stack.pop());
            }
        }
        Collections.reverse(trail);
        return trail;
    }

    private static boolean areNonIsolatedVerticesConnected(AdjacencyListGraph graph, int[] inDeg, int[] outDeg) {
        int v = graph.getVertices();
        int firstNonIsolated = -1;
        for (int i = 0; i < v; i++) {
            if (inDeg[i] > 0 || outDeg[i] > 0) {
                firstNonIsolated = i;
                break;
            }
        }
        if (firstNonIsolated == -1) {
            return false;
        }

        // Weak connectivity view for directed graphs; normal connectivity for undirected
        List<List<Integer>> undirectedView = new ArrayList<>(v);
        for (int i = 0; i < v; i++) {
            undirectedView.add(new ArrayList<>());
        }
        for (int u = 0; u < v; u++) {
            for (Edge e : graph.getNeighbors(u)) {
                undirectedView.get(u).add(e.to);
                undirectedView.get(e.to).add(u);
            }
        }

        boolean[] visited = new boolean[v];
        Queue<Integer> q = new ArrayDeque<>();
        visited[firstNonIsolated] = true;
        q.offer(firstNonIsolated);
        while (!q.isEmpty()) {
            int curr = q.poll();
            for (int nxt : undirectedView.get(curr)) {
                if (!visited[nxt]) {
                    visited[nxt] = true;
                    q.offer(nxt);
                }
            }
        }

        for (int i = 0; i < v; i++) {
            if ((inDeg[i] > 0 || outDeg[i] > 0) && !visited[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Counts the number of islands (4-directionally connected components of {@code 1}s)
     * on a defensive clone of {@code grid}.
     *
     * <p>Time Complexity: O(R * C), Space Complexity: O(R * C)
     *
     * @param grid 2D binary matrix ({@code 1} = land, {@code 0} = water)
     * @return number of islands
     */
    public static int countIslands(int[][] grid) {
        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            return 0;
        }
        int rows = grid.length;
        int cols = grid[0].length;
        int[][] copy = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                copy[r][c] = grid[r][c];
            }
        }

        int islands = 0;
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        Queue<int[]> queue = new ArrayDeque<>();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (copy[r][c] == 1) {
                    islands++;
                    copy[r][c] = 0;
                    queue.offer(new int[]{r, c});
                    while (!queue.isEmpty()) {
                        int[] cell = queue.poll();
                        for (int[] d : dirs) {
                            int nr = cell[0] + d[0];
                            int nc = cell[1] + d[1];
                            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && copy[nr][nc] == 1) {
                                copy[nr][nc] = 0;
                                queue.offer(new int[]{nr, nc});
                            }
                        }
                    }
                }
            }
        }
        return islands;
    }

    /**
     * Computes the Transitive Closure reachability matrix using Warshall's algorithm,
     * with {@code reach[i][i] = true}.
     *
     * <p>Time Complexity: O(V^3), Space Complexity: O(V^2)
     *
     * @param adjMatrix {@code V x V} adjacency matrix (non-zero denotes edge)
     * @return {@code V x V} boolean reachability matrix
     */
    public static boolean[][] transitiveClosure(int[][] adjMatrix) {
        if (adjMatrix == null || adjMatrix.length == 0) {
            throw new IllegalArgumentException("Adjacency matrix cannot be null or empty.");
        }
        int v = adjMatrix.length;
        boolean[][] reach = new boolean[v][v];
        for (int i = 0; i < v; i++) {
            for (int j = 0; j < v; j++) {
                reach[i][j] = (i == j) || (adjMatrix[i][j] != 0);
            }
        }

        for (int k = 0; k < v; k++) {
            for (int i = 0; i < v; i++) {
                if (!reach[i][k]) {
                    continue;
                }
                for (int j = 0; j < v; j++) {
                    reach[i][j] = reach[i][j] || (reach[i][k] && reach[k][j]);
                }
            }
        }
        return reach;
    }

    private static void validateGraph(AdjacencyListGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }
    }

    private static void validateUndirected(AdjacencyListGraph graph, String method) {
        validateGraph(graph);
        if (graph.isDirected()) {
            throw new IllegalArgumentException(method + " requires an undirected graph.");
        }
    }

    private static void validateVertex(AdjacencyListGraph graph, int v) {
        validateGraph(graph);
        if (v < 0 || v >= graph.getVertices()) {
            throw new IndexOutOfBoundsException("Vertex " + v + " out of bounds.");
        }
    }

    /**
     * Interactive CLI sub-menu for {@link GraphConnectivity} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("GRAPH CONNECTIVITY & PATHS (com.dsa.graphs)");
            System.out.println("   1. Check Connectivity Between Nodes");
            System.out.println("   2. Find All Simple Paths");
            System.out.println("   3. Articulation Points (Tarjan's)");
            System.out.println("   4. Bridges (Tarjan's)");
            System.out.println("   5. Hamiltonian Path & Cycle");
            System.out.println("   6. Eulerian Path & Cycle (Hierholzer's)");
            System.out.println("   7. Number of Islands (2D Grid)");
            System.out.println("   8. Transitive Closure (Warshall's)");
            System.out.println("   9. Run Full Quick Demo");
            System.out.println("  10. View Full GraphConnectivity.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 10);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = handleConnectivity(scanner);
                    case 2 -> shouldPause = handleAllPaths(scanner);
                    case 3 -> shouldPause = handleArticulationPoints(scanner);
                    case 4 -> shouldPause = handleBridges(scanner);
                    case 5 -> shouldPause = handleHamiltonian(scanner);
                    case 6 -> shouldPause = handleEulerian(scanner);
                    case 7 -> shouldPause = handleIslands(scanner);
                    case 8 -> shouldPause = handleTransitiveClosure(scanner);
                    case 9 -> runFullQuickDemo();
                    case 10 -> CodeViewer.viewFile(SOURCE_PATH);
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

    private static boolean handleConnectivity(Scanner scanner) {
        MenuPrinter.printSubHeader("Check Connectivity");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "isConnected");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createBridgeSample() : readGraph(scanner);
        int src = (mode == 1) ? 0 : InputHelper.readInt(scanner, "Enter source vertex: ");
        int dest = (mode == 1) ? 4 : InputHelper.readInt(scanner, "Enter destination vertex: ");
        System.out.println("  isConnected(" + src + ", " + dest + ") = " + isConnected(g, src, dest));
        return true;
    }

    private static boolean handleAllPaths(Scanner scanner) {
        MenuPrinter.printSubHeader("Find All Simple Paths");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "findAllPaths");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createBridgeSample() : readGraph(scanner);
        int src = (mode == 1) ? 0 : InputHelper.readInt(scanner, "Enter source vertex: ");
        int dest = (mode == 1) ? 4 : InputHelper.readInt(scanner, "Enter destination vertex: ");
        List<List<Integer>> paths = findAllPaths(g, src, dest);
        System.out.println("  Paths (" + paths.size() + "): " + paths);
        if (paths.size() >= MAX_SIMPLE_PATHS) {
            System.out.println("  [!] Output truncated at " + MAX_SIMPLE_PATHS + " paths.");
        }
        return true;
    }

    private static boolean handleArticulationPoints(Scanner scanner) {
        MenuPrinter.printSubHeader("Articulation Points (Tarjan's)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "findArticulationPoints");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createBridgeSample() : readGraph(scanner);
        g.display();
        System.out.println("  Articulation Points: " + findArticulationPoints(g));
        return true;
    }

    private static boolean handleBridges(Scanner scanner) {
        MenuPrinter.printSubHeader("Bridges (Tarjan's)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "findBridges");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createBridgeSample() : readGraph(scanner);
        g.display();
        List<int[]> bridges = findBridges(g);
        System.out.print("  Bridges: ");
        for (int[] b : bridges) {
            System.out.print("(" + b[0] + "-" + b[1] + ") ");
        }
        System.out.println();
        return true;
    }

    private static boolean handleHamiltonian(Scanner scanner) {
        MenuPrinter.printSubHeader("Hamiltonian Path & Cycle");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "findHamiltonianPath");
            CodeViewer.viewMethod(SOURCE_PATH, "findHamiltonianCycle");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createHamiltonianSample() : readGraph(scanner);
        g.display();
        System.out.println("  Hamiltonian Path : " + findHamiltonianPath(g));
        System.out.println("  Hamiltonian Cycle: " + findHamiltonianCycle(g));
        return true;
    }

    private static boolean handleEulerian(Scanner scanner) {
        MenuPrinter.printSubHeader("Eulerian Path & Cycle (Hierholzer's)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "findEulerianPath");
            CodeViewer.viewMethod(SOURCE_PATH, "findEulerianCycle");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createEulerianSample() : readGraph(scanner);
        g.display();
        System.out.println("  Eulerian Path : " + findEulerianPath(g));
        System.out.println("  Eulerian Cycle: " + findEulerianCycle(g));
        return true;
    }

    private static boolean handleIslands(Scanner scanner) {
        MenuPrinter.printSubHeader("Number of Islands");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "countIslands");
            return true;
        }
        int[][] grid;
        if (mode == 1) {
            grid = new int[][]{
                    {1, 1, 0, 0, 0},
                    {1, 1, 0, 0, 0},
                    {0, 0, 1, 0, 0},
                    {0, 0, 0, 1, 1}
            };
        } else {
            int rows = InputHelper.readIntInRange(scanner, "Enter rows (1..20): ", 1, 20);
            int cols = InputHelper.readIntInRange(scanner, "Enter cols (1..20): ", 1, 20);
            grid = new int[rows][cols];
            for (int r = 0; r < rows; r++) {
                int[] row = InputHelper.readIntArray(scanner, "Row " + r + " (" + cols + " values 0/1): ");
                for (int c = 0; c < Math.min(cols, row.length); c++) {
                    grid[r][c] = row[c] == 0 ? 0 : 1;
                }
            }
        }
        System.out.println("  Islands count = " + countIslands(grid));
        return true;
    }

    private static boolean handleTransitiveClosure(Scanner scanner) {
        MenuPrinter.printSubHeader("Transitive Closure (Warshall's)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "transitiveClosure");
            return true;
        }
        int[][] mat;
        if (mode == 1) {
            mat = new int[][]{
                    {0, 1, 0, 0},
                    {0, 0, 1, 0},
                    {0, 0, 0, 1},
                    {0, 0, 0, 0}
            };
        } else {
            AdjacencyListGraph g = readGraph(scanner);
            int v = g.getVertices();
            mat = new int[v][v];
            for (int u = 0; u < v; u++) {
                for (Edge e : g.getNeighbors(u)) {
                    mat[u][e.to] = 1;
                }
            }
        }
        boolean[][] tc = transitiveClosure(mat);
        for (int i = 0; i < tc.length; i++) {
            System.out.print("  " + i + ": ");
            for (int j = 0; j < tc.length; j++) {
                System.out.print((tc[i][j] ? 1 : 0) + " ");
            }
            System.out.println();
        }
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Graph Connectivity & Paths");
        AdjacencyListGraph bridgeG = createBridgeSample();
        System.out.println("1. Reachability & All Paths (0 -> 4):");
        System.out.println("   isConnected(0, 4) = " + isConnected(bridgeG, 0, 4));
        System.out.println("   findAllPaths(0, 4)= " + findAllPaths(bridgeG, 0, 4));

        System.out.println("\n2. Tarjan's Articulation Points & Bridges:");
        System.out.println("   Articulation Points: " + findArticulationPoints(bridgeG));
        System.out.print("   Bridges            : ");
        for (int[] b : findBridges(bridgeG)) {
            System.out.print("(" + b[0] + "-" + b[1] + ") ");
        }
        System.out.println();

        System.out.println("\n3. Hamiltonian Path & Cycle:");
        AdjacencyListGraph ham = createHamiltonianSample();
        System.out.println("   Path : " + findHamiltonianPath(ham));
        System.out.println("   Cycle: " + findHamiltonianCycle(ham));

        System.out.println("\n4. Eulerian Path & Cycle (Hierholzer's):");
        AdjacencyListGraph eul = createEulerianSample();
        System.out.println("   Path : " + findEulerianPath(eul));
        System.out.println("   Cycle: " + findEulerianCycle(eul));

        int[][] grid = {{1, 1, 0, 0}, {1, 0, 0, 1}, {0, 0, 1, 1}};
        System.out.println("\n5. Number of Islands: " + countIslands(grid));

        int[][] adj = {{0, 1, 0}, {0, 0, 1}, {0, 0, 0}};
        boolean[][] tc = transitiveClosure(adj);
        System.out.println("6. Transitive Closure reach[0][2] = " + tc[0][2] + ", reach[2][0] = " + tc[2][0]);
    }

    private static AdjacencyListGraph readGraph(Scanner scanner) {
        int v = InputHelper.readIntInRange(scanner, "Enter vertices (1..30): ", 1, 30);
        int e = InputHelper.readIntInRange(scanner, "Enter edges (0..150): ", 0, 150);
        System.out.println("  [1] Undirected  [2] Directed");
        int dir = InputHelper.readIntInRange(scanner, "Choose type (1-2): ", 1, 2);
        AdjacencyListGraph g = new AdjacencyListGraph(v, dir == 2);
        for (int i = 0; i < e; i++) {
            int[] pair = InputHelper.readIntArray(scanner, "Edge " + (i + 1) + " (u v): ");
            if (pair.length < 2) {
                i--;
                continue;
            }
            g.addEdge(pair[0], pair[1]);
        }
        return g;
    }

    private static AdjacencyListGraph createBridgeSample() {
        AdjacencyListGraph g = new AdjacencyListGraph(5, false);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        g.addEdge(2, 0);
        g.addEdge(1, 3);
        g.addEdge(3, 4);
        return g;
    }

    private static AdjacencyListGraph createHamiltonianSample() {
        AdjacencyListGraph g = new AdjacencyListGraph(4, false);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        g.addEdge(2, 3);
        g.addEdge(3, 0);
        g.addEdge(0, 2);
        return g;
    }

    private static AdjacencyListGraph createEulerianSample() {
        AdjacencyListGraph g = new AdjacencyListGraph(4, false);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        g.addEdge(2, 3);
        g.addEdge(3, 0);
        return g;
    }
}
