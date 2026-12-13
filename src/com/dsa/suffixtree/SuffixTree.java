package com.dsa.suffixtree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Pure-Java Suffix Tree built with Ukkonen's linear-time ({@code O(n)}) algorithm
 * using a shared global {@link End} reference for leaves and explicit Suffix Links.
 * Implements all 7 Topic 9 string operations.
 */
public class SuffixTree {

    private static final char TERM = '\u0001';
    private static final char SEP = '\u0002';

    private static class End {
        int end;

        End(int end) {
            this.end = end;
        }
    }

    private static class Node {
        final int id;
        final Map<Character, Node> children = new TreeMap<>();
        int start;
        End end;
        Node suffixLink;
        int suffixIndex = -1;

        Node(int id, int start, End end, Node suffixLink) {
            this.id = id;
            this.start = start;
            this.end = end;
            this.suffixLink = suffixLink;
        }
    }

    private String text;
    private String rawInput;
    private Node root;
    private Node activeNode;
    private int activeEdge;
    private int activeLength;
    private int remainingSuffixCount;
    private Node lastNewNode;
    private End leafEnd;
    private int nextId;

    /**
     * Constructs an unbuilt {@code SuffixTree}. Call {@link #build(String)} before querying.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public SuffixTree() {
    }

    /**
     * Builds the Suffix Tree for {@code input} in linear time using Ukkonen's algorithm.
     * Internally appends an unused sentinel terminator so all suffixes end at distinct leaves.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param input non-null, non-empty source string
     * @throws IllegalArgumentException if {@code input} is null or empty
     */
    public void build(String input) {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("Input string cannot be null or empty.");
        }
        this.rawInput = input;
        buildInternal(input + TERM);
    }

    private void buildInternal(String fullText) {
        this.text = fullText;
        this.nextId = 0;
        this.leafEnd = new End(-1);
        this.root = new Node(nextId++, -1, new End(-1), null);
        this.root.suffixLink = this.root;
        this.activeNode = this.root;
        this.activeEdge = -1;
        this.activeLength = 0;
        this.remainingSuffixCount = 0;
        this.lastNewNode = null;

        for (int pos = 0; pos < text.length(); pos++) {
            extend(pos);
        }
        setSuffixIndexByDFS(root, 0);
    }

    /**
     * Executes one phase of Ukkonen's algorithm for character {@code text.charAt(pos)},
     * applying Extension Rules 1, 2, and 3 and maintaining Suffix Links.
     *
     * <p>Time Complexity: O(1) amortized per character, Space Complexity: O(1)
     *
     * @param pos current character index in {@code text}
     */
    private void extend(int pos) {
        leafEnd.end = pos;
        remainingSuffixCount++;
        lastNewNode = null;

        while (remainingSuffixCount > 0) {
            if (activeLength == 0) {
                activeEdge = pos;
            }
            char activeChar = text.charAt(activeEdge);
            Node next = activeNode.children.get(activeChar);

            if (next == null) {
                // Rule 2: create a new leaf edge
                activeNode.children.put(activeChar, new Node(nextId++, pos, leafEnd, root));
                if (lastNewNode != null) {
                    lastNewNode.suffixLink = activeNode;
                    lastNewNode = null;
                }
            } else {
                if (walkDown(next)) {
                    continue;
                }
                // Rule 3: character already exists on edge (showstopper)
                if (text.charAt(next.start + activeLength) == text.charAt(pos)) {
                    if (lastNewNode != null && activeNode != root) {
                        lastNewNode.suffixLink = activeNode;
                        lastNewNode = null;
                    }
                    activeLength++;
                    break;
                }

                // Rule 2: split the existing edge and insert internal node
                End splitEnd = new End(next.start + activeLength - 1);
                Node split = new Node(nextId++, next.start, splitEnd, root);
                activeNode.children.put(activeChar, split);

                split.children.put(text.charAt(pos), new Node(nextId++, pos, leafEnd, root));
                next.start += activeLength;
                split.children.put(text.charAt(next.start), next);

                if (lastNewNode != null) {
                    lastNewNode.suffixLink = split;
                }
                lastNewNode = split;
            }

            remainingSuffixCount--;
            if (activeNode == root && activeLength > 0) {
                activeLength--;
                activeEdge = pos - remainingSuffixCount + 1;
            } else if (activeNode != root) {
                activeNode = activeNode.suffixLink;
            }
        }
    }

    private boolean walkDown(Node next) {
        int len = edgeLength(next);
        if (activeLength >= len) {
            activeEdge += len;
            activeLength -= len;
            activeNode = next;
            return true;
        }
        return false;
    }

    private int edgeLength(Node node) {
        return node == root ? 0 : node.end.end - node.start + 1;
    }

    private void setSuffixIndexByDFS(Node node, int labelHeight) {
        if (node != root && node.children.isEmpty()) {
            node.suffixIndex = text.length() - labelHeight;
            return;
        }
        for (Node child : node.children.values()) {
            setSuffixIndexByDFS(child, labelHeight + edgeLength(child));
        }
    }

    /**
     * Finds all 0-based starting indices where {@code pattern} occurs in the indexed string.
     *
     * <p>Time Complexity: O(m + occ) where {@code m = pattern.length()}, Space Complexity: O(occ)
     *
     * @param pattern search pattern
     * @return sorted list of starting indices (empty if not found)
     */
    public List<Integer> patternMatch(String pattern) {
        List<Integer> matches = new ArrayList<>();
        if (root == null || pattern == null || pattern.isEmpty()) {
            return matches;
        }
        Node target = matchPath(pattern);
        if (target == null) {
            return matches;
        }
        collectSuffixIndices(target, matches);
        Collections.sort(matches);
        return matches;
    }

    /**
     * Checks whether {@code sub} appears as a contiguous substring of the indexed string.
     *
     * <p>Time Complexity: O(m) where {@code m = sub.length()}, Space Complexity: O(1)
     *
     * @param sub substring to check
     * @return {@code true} if {@code sub} is present
     */
    public boolean containsSubstring(String sub) {
        if (root == null || sub == null || sub.isEmpty()) {
            return false;
        }
        return matchPath(sub) != null;
    }

    /**
     * Finds the Longest Common Substring of {@code s1} and {@code s2} by building
     * a Generalized Suffix Tree on {@code s1 + SEP + s2 + TERM} and finding the
     * deepest internal node reachable from suffixes of both strings.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param s1 first string
     * @param s2 second string
     * @return longest common substring (empty string if none)
     */
    public static String longestCommonSubstring(String s1, String s2) {
        if (s1 == null || s2 == null || s1.isEmpty() || s2.isEmpty()) {
            return "";
        }
        SuffixTree gst = new SuffixTree();
        gst.rawInput = s1 + SEP + s2;
        gst.buildInternal(s1 + SEP + s2 + TERM);

        int splitPos = s1.length();
        int[] bestLen = {0};
        int[] bestStart = {0};
        lcsDfs(gst.root, gst, splitPos, 0, bestLen, bestStart);
        return bestLen[0] == 0 ? "" : gst.text.substring(bestStart[0], bestStart[0] + bestLen[0]);
    }

    private static int lcsDfs(Node node, SuffixTree gst, int splitPos, int depth, int[] bestLen, int[] bestStart) {
        if (node != gst.root && node.children.isEmpty()) {
            if (node.suffixIndex < splitPos) {
                return 1;
            }
            if (node.suffixIndex > splitPos) {
                return 2;
            }
            return 0;
        }
        int mask = 0;
        for (Node child : node.children.values()) {
            int childMask = lcsDfs(child, gst, splitPos, depth + gst.edgeLength(child), bestLen, bestStart);
            mask |= childMask;
        }
        if (node != gst.root && mask == 3 && depth > bestLen[0]) {
            bestLen[0] = depth;
            bestStart[0] = node.end.end - depth + 1;
        }
        return mask;
    }

    /**
     * Finds the Longest Repeated Substring in the currently built string by locating
     * the deepest internal node (with at least 2 leaf descendants).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @return longest repeated substring, or {@code ""} if no character repeats
     */
    public String longestRepeatedSubstring() {
        if (root == null || rawInput.length() <= 1) {
            return "";
        }
        int[] bestLen = {0};
        String[] bestStr = {""};
        lrsDfs(root, new StringBuilder(), bestLen, bestStr);
        return bestStr[0];
    }

    private void lrsDfs(Node node, StringBuilder path, int[] bestLen, String[] bestStr) {
        if (node != root && node.children.isEmpty()) {
            return; // leaf
        }
        if (node != root && path.length() > bestLen[0]) {
            bestLen[0] = path.length();
            bestStr[0] = path.toString();
        }
        for (Node child : node.children.values()) {
            int prevLen = path.length();
            int endIdx = Math.min(child.end.end, text.length() - 2); // exclude TERM
            if (child.start <= endIdx) {
                path.append(text, child.start, endIdx + 1);
            }
            lrsDfs(child, path, bestLen, bestStr);
            path.setLength(prevLen);
        }
    }

    /**
     * Counts how many times {@code sub} occurs in the indexed string.
     *
     * <p>Time Complexity: O(m + occ), Space Complexity: O(h) recursion stack
     *
     * @param sub substring to count
     * @return occurrence count ({@code 0} if absent)
     */
    public int substringFrequency(String sub) {
        if (root == null || sub == null || sub.isEmpty()) {
            return 0;
        }
        Node target = matchPath(sub);
        return target == null ? 0 : countLeaves(target);
    }

    /**
     * Computes the Levenshtein Edit Distance (minimum insertions, deletions, and
     * substitutions) to transform {@code s1} into {@code s2}.
     *
     * <p>Time Complexity: O(n * m), Space Complexity: O(n * m)
     *
     * @param s1 first string
     * @param s2 second string
     * @return minimum edit operations
     * @throws IllegalArgumentException if either string is null
     */
    public static int editDistance(String s1, String s2) {
        if (s1 == null || s2 == null) {
            throw new IllegalArgumentException("Strings cannot be null.");
        }
        int n = s1.length();
        int m = s2.length();
        int[][] dp = new int[n + 1][m + 1];

        for (int i = 0; i <= n; i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= m; j++) {
            dp[0][j] = j;
        }
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }
        return dp[n][m];
    }

    /**
     * Finds all distinct palindromic substrings of {@code s} in sorted order using
     * center expansion across all {@code 2n - 1} centers.
     *
     * <p>Time Complexity: O(n^2), Space Complexity: O(n^2) worst-case for distinct palindromes
     *
     * @param s input string
     * @return sorted list of distinct palindromic substrings
     */
    public static List<String> findAllPalindromicSubstrings(String s) {
        if (s == null || s.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> palindromes = new TreeSet<>();
        int n = s.length();
        for (int center = 0; center < n; center++) {
            expandCenter(s, center, center, palindromes);
            expandCenter(s, center, center + 1, palindromes);
        }
        return new ArrayList<>(palindromes);
    }

    private static void expandCenter(String s, int left, int right, Set<String> out) {
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
            out.add(s.substring(left, right + 1));
            left--;
            right++;
        }
    }

    /**
     * Prints the Suffix Tree hierarchy with node IDs, edge labels, leaf suffix indices,
     * and explicit Suffix Link targets.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     */
    public void displayTree() {
        if (root == null) {
            System.out.println("  [Suffix Tree is not built]");
            return;
        }
        System.out.println("  Suffix Tree for \"" + rawInput + "\" (Node#0 is root):");
        displayRec(root, 0);
    }

    private void displayRec(Node node, int level) {
        for (Node child : node.children.values()) {
            String edge = formatLabel(text.substring(child.start, child.end.end + 1));
            StringBuilder line = new StringBuilder();
            line.append("  ").append("  ".repeat(level))
                    .append("Node#").append(node.id)
                    .append(" --\"").append(edge).append("\"--> Node#").append(child.id);
            if (child.children.isEmpty()) {
                line.append(" [leaf=").append(child.suffixIndex).append("]");
            } else {
                line.append(" [suffixLink -> Node#").append(child.suffixLink.id).append("]");
            }
            System.out.println(line);
            displayRec(child, level + 1);
        }
    }

    private Node matchPath(String pattern) {
        Node curr = root;
        int idx = 0;
        while (idx < pattern.length()) {
            Node child = curr.children.get(pattern.charAt(idx));
            if (child == null) {
                return null;
            }
            int edgeLen = edgeLength(child);
            for (int k = 0; k < edgeLen && idx < pattern.length(); k++, idx++) {
                if (text.charAt(child.start + k) != pattern.charAt(idx)) {
                    return null;
                }
            }
            curr = child;
        }
        return curr;
    }

    private void collectSuffixIndices(Node node, List<Integer> indices) {
        if (node != root && node.children.isEmpty()) {
            indices.add(node.suffixIndex);
            return;
        }
        for (Node child : node.children.values()) {
            collectSuffixIndices(child, indices);
        }
    }

    private int countLeaves(Node node) {
        if (node != root && node.children.isEmpty()) {
            return 1;
        }
        int total = 0;
        for (Node child : node.children.values()) {
            total += countLeaves(child);
        }
        return total;
    }

    private static String formatLabel(String s) {
        return s.replace(TERM, '$').replace(SEP, '#');
    }
}
