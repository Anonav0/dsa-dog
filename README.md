# Modular Java DSA CLI Suite

A lightweight, zero-dependency, menu-driven **Data Structures & Algorithms (DSA)** console application written in **Java (JDK 17+)**. All core data structures and algorithms across 17 categories are implemented from scratch without external libraries or `java.util` collection shortcuts.

## Features

- **Zero External Dependencies:** Pure Java Standard Library only.
- **Registry-Based Menu Engine:** Built around `DsaModule` (`com.dsa.core`) so each topic plugs into `Main` with a single registration line.
- **Safe Console I/O:** `InputHelper` uses line-based parsing to prevent `Scanner` newline buffer bugs and `InputMismatchException` crashes.
- **Tri-Mode Execution:** Every topic supports **Quick Demo** (pre-loaded sample data with step-by-step output), **Custom Input**, and **View Code** (live source & complexity inspection).
- **Live Source Code Viewer:** `CodeViewer` reads `.java` files directly from `src/` at runtime with formatted line numbers and method-level extraction.
- **Complexity Annotations:** Core methods include time and space complexity (`O(...)`) documentation.

## Project Structure

```text
src/
└── com/
    └── dsa/
        ├── Main.java               # Entry point & dynamic module registry
        ├── core/
        │   ├── DsaModule.java      # Module contract (getName, run)
        │   ├── InputHelper.java    # Safe console input utilities
        │   ├── MenuPrinter.java    # ASCII headers and dividers
        │   └── CodeViewer.java     # Live source code & method viewer
        ├── arrays/                 # Topic 1: Arrays (ArrayOps, ArrayModule)
        ├── linkedlists/            # Topic 2: Linked Lists (Singly, Doubly, Circular, LinkedListModule)
        ├── stacks/                 # Topic 3: Stacks (ArrayStack, LinkedListStack, StackModule)
        ├── queues/                 # Topic 4: Queues & Priority Queues (Array, LinkedList, Priority, QueueModule)
        ├── hashing/                # Topic 5: Hash Tables (HashFunctions, Chaining, OpenAddressing, HashTableModule)
        ├── trees/                  # Topic 6: Trees (Binary, N-ary, TST, B/B+, Cartesian, Splay, KD, TreeModule)
        ├── bst/                    # Topic 7: Binary Search Trees (BST, AVL, RedBlack, BstModule)
        ├── heaps/                  # Topic 8: Heaps (BinaryHeap, FibonacciHeap, HeapModule)
        ├── suffixtree/             # Topic 9: Suffix Trees (SuffixTree, SuffixTreeModule)
        ├── trie/                   # Topic 10: Tries (Trie, TrieModule)
        ├── disjointset/            # Topic 11: Disjoint Set (DisjointSet, DisjointSetModule)
        ├── graphs/                 # Topic 12: Graphs (Complete 8-file suite + GraphModule)
        ├── searching/              # Topic 13: Searching Algorithms (SearchAlgorithms, SearchingModule)
        ├── sorting/                # Topic 14: Sorting Algorithms (Core, Advanced, Specialized, SortingModule)
        ├── greedy/                 # Topic 15: Greedy Algorithms (GreedyAlgorithms, GreedyModule)
        ├── backtracking/           # Topic 16: Backtracking Algorithms (BacktrackingAlgorithms, BacktrackingModule)
        └── dp/                     # Topic 17: Dynamic Programming (DynamicProgrammingAlgorithms, DynamicProgrammingModule)
```

## Build & Run

Requires **JDK 17+**.

### Linux / macOS

```bash
mkdir -p bin
javac --release 17 -d bin $(find src -name "*.java")
java -cp bin com.dsa.Main
```

### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force -Path bin | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -d bin $files
java -cp bin com.dsa.Main
```

### Windows (CMD)

```cmd
if not exist bin mkdir bin
dir /s /B src\*.java > sources.txt
javac --release 17 -d bin @sources.txt
del sources.txt
java -cp bin com.dsa.Main
```

## Build Roadmap

- [x] **Phase 0:** Core Framework (`Main`, `DsaModule`, `InputHelper`, `MenuPrinter`, `CodeViewer`)
- [x] **Phase 1A:** Arrays (`ArrayOps`, `ArrayModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 1B:** Singly Linked List (`SinglyLinkedList` — Tri-Mode + `CodeViewer`)
- [x] **Phase 1C:** Doubly Linked List (`DoublyLinkedList` — Tri-Mode + `CodeViewer`)
- [x] **Phase 1D:** Circular Linked List + Unified `LinkedListModule` (`CircularLinkedList`, `LinkedListModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 2A:** Stacks (`ArrayStack`, `LinkedListStack`, `StackModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 2B:** Standard Queues (`ArrayQueue`, `LinkedListQueue` — Tri-Mode + `CodeViewer`)
- [x] **Phase 2C:** Priority Queue + Unified `QueueModule` (`CustomPriorityQueue`, `QueueModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 3A:** Searching Algorithms (`SearchAlgorithms`, `SearchingModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 3B:** Core & Classical Advanced Sorts (`CoreSorts`, `AdvancedSorts` — 15 algorithms)
- [x] **Phase 3C:** Specialized Sorts & Unified `SortingModule` (`SpecializedSorts`, `SortingModule` — 27 algorithms + Benchmark + `CodeViewer`)
- [x] **Phase 4A:** Hash Tables (`HashFunctions`, `ChainingHashTable`, `OpenAddressingHashTable`, `HashTableModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 4B:** Trie (`Trie`, `TrieModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 4C:** Disjoint Set (`DisjointSet`, `DisjointSetModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 5A:** Core Binary Tree & Binary Search Tree (`BinaryTree`, `BinarySearchTree` — Tri-Mode + `CodeViewer`)
- [x] **Phase 5B:** AVL Tree, Red-Black Tree & Unified `BstModule` (`AvlTree`, `RedBlackTree`, `BstModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 5C:** Multi-Way Trees (`NaryTree`, `BTree`, `BPlusTree` — Tri-Mode + `CodeViewer`)
- [x] **Phase 5D:** Specialized Trees & Unified `TreeModule` (`TernarySearchTree`, `CartesianTree`, `SplayTree`, `KdTree`, `TreeModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 6A:** Binary Heap — Min & Max (`BinaryHeap` — Tri-Mode + `CodeViewer`)
- [x] **Phase 6B:** Fibonacci Heap & Unified `HeapModule` (`FibonacciHeap`, `HeapModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 6C:** Suffix Tree & `SuffixTreeModule` (`SuffixTree` Ukkonen's + 7 ops — Tri-Mode + `CodeViewer`)
- [x] **Phase 7A:** Graph Representations & Traversals (`AdjacencyMatrixGraph`, `AdjacencyListGraph`, `GraphTraversals` — Tri-Mode + `CodeViewer`)
- [x] **Phase 7B:** Shortest Path & MST (`ShortestPathAlgorithms`, `MstAlgorithms` — Tri-Mode + `CodeViewer`)
- [x] **Phase 7C:** Connectivity, Paths, Cycles & Topo Sort (`GraphConnectivity`, `CycleAndTopoSort` — Tri-Mode + `CodeViewer`)
- [x] **Phase 7D:** Network Flow & Unified `GraphModule` (`FlowNetworkAlgorithms`, `GraphModule` — Tri-Mode + `CodeViewer`)
- [x] **Phase 8A:** Greedy Algorithms (`GreedyAlgorithms`, `GreedyModule` — 10 algorithms, Tri-Mode + `CodeViewer`)
- [x] **Phase 8B:** Backtracking Algorithms (`BacktrackingAlgorithms`, `BacktrackingModule` — 9 algorithms, Tri-Mode + `CodeViewer`)
- [x] **Phase 8C:** Dynamic Programming (`DynamicProgrammingAlgorithms`, `DynamicProgrammingModule` — 10 algorithms, Tri-Mode + `CodeViewer`)
