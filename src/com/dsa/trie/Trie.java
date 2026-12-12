package com.dsa.trie;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java Trie (Prefix Tree) implementation built from scratch using a fixed
 * {@code TrieNode[26]} child array for lowercase English letters ({@code a-z}),
 * supporting word frequency counts, prefix autocomplete, branch pruning on delete,
 * and Longest Common Prefix computation.
 */
public class Trie {

    private static class TrieNode {
        final TrieNode[] children = new TrieNode[26];
        int wordCount;
        int prefixCount;
        boolean isEndOfWord;
    }

    private final TrieNode root;

    /**
     * Constructs an empty {@code Trie}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public Trie() {
        this.root = new TrieNode();
    }

    /**
     * Inserts {@code word} (trimmed and lowercased) into the Trie, updating
     * {@code prefixCount} along the path and {@code wordCount} at the terminal node.
     *
     * <p>Time Complexity: O(L) where {@code L = word.length()}, Space Complexity: O(L)
     *
     * @param word alphabetic word ({@code a-z})
     * @throws IllegalArgumentException if {@code word} is null, empty, or contains non-alphabetic characters
     */
    public void insert(String word) {
        String clean = normalizeAndValidate(word);
        TrieNode curr = root;
        curr.prefixCount++;

        for (int i = 0; i < clean.length(); i++) {
            int idx = clean.charAt(i) - 'a';
            if (curr.children[idx] == null) {
                curr.children[idx] = new TrieNode();
            }
            curr = curr.children[idx];
            curr.prefixCount++;
        }
        curr.wordCount++;
        curr.isEndOfWord = true;
    }

    /**
     * Returns {@code true} if {@code word} is currently stored in the Trie ({@code wordCount > 0}).
     *
     * <p>Time Complexity: O(L), Space Complexity: O(1)
     *
     * @param word alphabetic word to search
     * @return {@code true} if present
     * @throws IllegalArgumentException if {@code word} is invalid
     */
    public boolean search(String word) {
        String clean = normalizeAndValidate(word);
        TrieNode node = findNode(clean);
        return node != null && node.wordCount > 0;
    }

    /**
     * Returns {@code true} if any stored word starts with {@code prefix}.
     *
     * <p>Time Complexity: O(P) where {@code P = prefix.length()}, Space Complexity: O(1)
     *
     * @param prefix alphabetic prefix
     * @return {@code true} if at least one word has this prefix
     * @throws IllegalArgumentException if {@code prefix} is invalid
     */
    public boolean startsWith(String prefix) {
        String clean = normalizeAndValidate(prefix);
        TrieNode node = findNode(clean);
        return node != null && node.prefixCount > 0;
    }

    /**
     * Returns all distinct words in the Trie that begin with {@code prefix}
     * in lexicographical order.
     *
     * <p>Time Complexity: O(P + K) where {@code K} is total characters in matching words,
     * Space Complexity: O(K)
     *
     * @param prefix alphabetic prefix
     * @return list of matching words
     * @throws IllegalArgumentException if {@code prefix} is invalid
     */
    public List<String> getWordsWithPrefix(String prefix) {
        String clean = normalizeAndValidate(prefix);
        List<String> results = new ArrayList<>();
        TrieNode node = findNode(clean);
        if (node == null) {
            return results;
        }
        collectWords(node, new StringBuilder(clean), results);
        return results;
    }

    /**
     * Deletes one occurrence of {@code word} from the Trie. If {@code word} is not present,
     * returns {@code false} without modifying any counts. Prunes child links when
     * {@code prefixCount} drops to {@code 0}.
     *
     * <p>Time Complexity: O(L), Space Complexity: O(1)
     *
     * @param word alphabetic word to delete
     * @return {@code true} if one occurrence was removed, {@code false} if not found
     * @throws IllegalArgumentException if {@code word} is invalid
     */
    public boolean delete(String word) {
        String clean = normalizeAndValidate(word);
        TrieNode terminal = findNode(clean);
        if (terminal == null || terminal.wordCount == 0) {
            return false;
        }

        TrieNode curr = root;
        curr.prefixCount--;
        for (int i = 0; i < clean.length(); i++) {
            int idx = clean.charAt(i) - 'a';
            TrieNode child = curr.children[idx];
            child.prefixCount--;
            if (child.prefixCount == 0) {
                curr.children[idx] = null;
                return true;
            }
            curr = child;
        }
        curr.wordCount--;
        if (curr.wordCount == 0) {
            curr.isEndOfWord = false;
        }
        return true;
    }

    /**
     * Returns the exact number of times {@code word} is currently stored in the Trie.
     *
     * <p>Time Complexity: O(L), Space Complexity: O(1)
     *
     * @param word alphabetic word
     * @return frequency count ({@code 0} if absent)
     * @throws IllegalArgumentException if {@code word} is invalid
     */
    public int countWord(String word) {
        String clean = normalizeAndValidate(word);
        TrieNode node = findNode(clean);
        return node == null ? 0 : node.wordCount;
    }

    /**
     * Computes the Longest Common Prefix shared by all words currently in the Trie.
     *
     * <p>Time Complexity: O(S) where {@code S} is shortest word length, Space Complexity: O(1) extra
     *
     * @return longest common prefix, or {@code ""} if empty or no shared prefix exists
     */
    public String longestCommonPrefix() {
        if (root.prefixCount == 0) {
            return "";
        }
        StringBuilder lcp = new StringBuilder();
        TrieNode curr = root;
        while (!curr.isEndOfWord) {
            int childCount = 0;
            int onlyIdx = -1;
            for (int i = 0; i < 26; i++) {
                if (curr.children[i] != null) {
                    childCount++;
                    onlyIdx = i;
                }
            }
            if (childCount != 1) {
                break;
            }
            lcp.append((char) ('a' + onlyIdx));
            curr = curr.children[onlyIdx];
        }
        return lcp.toString();
    }

    /**
     * Returns {@code true} if the Trie contains no words.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return root.prefixCount == 0;
    }

    /**
     * Prints all stored words with their insertion counts in lexicographical order.
     *
     * <p>Time Complexity: O(N * L) total characters, Space Complexity: O(L) recursion stack
     */
    public void displayAllWords() {
        if (isEmpty()) {
            System.out.println("  Trie is empty.");
            return;
        }
        printWords(root, new StringBuilder());
    }

    private TrieNode findNode(String clean) {
        TrieNode curr = root;
        for (int i = 0; i < clean.length(); i++) {
            int idx = clean.charAt(i) - 'a';
            if (curr.children[idx] == null) {
                return null;
            }
            curr = curr.children[idx];
        }
        return curr;
    }

    private void collectWords(TrieNode node, StringBuilder path, List<String> results) {
        if (node.isEndOfWord && node.wordCount > 0) {
            results.add(path.toString());
        }
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                path.append((char) ('a' + i));
                collectWords(node.children[i], path, results);
                path.deleteCharAt(path.length() - 1);
            }
        }
    }

    private void printWords(TrieNode node, StringBuilder path) {
        if (node.isEndOfWord && node.wordCount > 0) {
            System.out.println("  - " + path + " (count=" + node.wordCount + ")");
        }
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                path.append((char) ('a' + i));
                printWords(node.children[i], path);
                path.deleteCharAt(path.length() - 1);
            }
        }
    }

    private static String normalizeAndValidate(String word) {
        if (word == null) {
            throw new IllegalArgumentException("Word cannot be null.");
        }
        String trimmed = word.trim().toLowerCase();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Word cannot be empty.");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c < 'a' || c > 'z') {
                throw new IllegalArgumentException(
                        "Invalid character '" + c + "' in \"" + word + "\". Only letters a-z are supported.");
            }
        }
        return trimmed;
    }
}
