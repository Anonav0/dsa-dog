package com.dsa.greedy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

/**
 * Pure-Java implementations of all 10 Topic 15 Greedy Algorithms built from scratch.
 * Never mutates caller input arrays.
 */
public final class GreedyAlgorithms {

    private GreedyAlgorithms() {
    }

    /**
     * Result container for Job Sequencing with Deadlines.
     */
    public record JobResult(List<Character> scheduledJobs, int totalProfit) {
    }

    private static class HuffmanNode implements Comparable<HuffmanNode> {
        final char ch;
        final int freq;
        final HuffmanNode left;
        final HuffmanNode right;

        HuffmanNode(char ch, int freq, HuffmanNode left, HuffmanNode right) {
            this.ch = ch;
            this.freq = freq;
            this.left = left;
            this.right = right;
        }

        boolean isLeaf() {
            return left == null && right == null;
        }

        @Override
        public int compareTo(HuffmanNode other) {
            return Integer.compare(this.freq, other.freq);
        }
    }

    /**
     * Greedily selects the largest valid coins to make {@code amount}.
     * Note: Greedy is optimal for canonical coin systems (e.g., 1, 2, 5, 10, 20, 50, 100)
     * but can be suboptimal for arbitrary non-canonical denominations.
     *
     * <p>Time Complexity: O(k log k + amount / minCoin), Space Complexity: O(k)
     *
     * @param coins  available denominations
     * @param amount target non-negative amount
     * @return list of chosen coins
     * @throws IllegalArgumentException if {@code amount < 0}
     * @throws IllegalStateException    if exact change cannot be made
     */
    public static List<Integer> greedyCoinChange(int[] coins, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative: " + amount);
        }
        List<Integer> chosen = new ArrayList<>();
        if (amount == 0) {
            return chosen;
        }
        if (coins == null || coins.length == 0) {
            throw new IllegalStateException("No coins available to make amount " + amount + ".");
        }

        int[] sorted = coins.clone();
        Arrays.sort(sorted);
        int rem = amount;
        for (int i = sorted.length - 1; i >= 0 && rem > 0; i--) {
            int coin = sorted[i];
            if (coin <= 0) {
                continue;
            }
            while (rem >= coin) {
                chosen.add(coin);
                rem -= coin;
            }
        }
        if (rem > 0) {
            throw new IllegalStateException(
                    "Exact change cannot be made greedily (remaining=" + rem + ").");
        }
        return chosen;
    }

    /**
     * Selects the maximum number of non-overlapping activities sorted by finish time.
     *
     * <p>Time Complexity: O(n log n), Space Complexity: O(n)
     *
     * @param start activity start times
     * @param end   activity finish times
     * @return original 0-based indices of selected activities
     */
    public static List<Integer> activitySelection(int[] start, int[] end) {
        List<Integer> selected = new ArrayList<>();
        if (start == null || end == null || start.length == 0 || start.length != end.length) {
            return selected;
        }
        int n = start.length;
        int[][] activities = new int[n][3];
        for (int i = 0; i < n; i++) {
            activities[i][0] = i;
            activities[i][1] = start[i];
            activities[i][2] = end[i];
        }
        Arrays.sort(activities, (a, b) -> Integer.compare(a[2], b[2]));

        int lastEnd = Integer.MIN_VALUE;
        for (int[] act : activities) {
            if (act[1] >= lastEnd) {
                selected.add(act[0]);
                lastEnd = act[2];
            }
        }
        return selected;
    }

    /**
     * Solves the Fractional Knapsack problem by sorting items by {@code value / weight}
     * ratio descending and taking whole items or an exact fraction.
     *
     * <p>Time Complexity: O(n log n), Space Complexity: O(n)
     *
     * @param weights  item weights (positive)
     * @param values   item values
     * @param capacity knapsack capacity
     * @return maximum achievable value
     */
    public static double fractionalKnapsack(int[] weights, int[] values, int capacity) {
        if (capacity <= 0 || weights == null || values == null
                || weights.length == 0 || weights.length != values.length) {
            return 0.0;
        }
        int n = weights.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            if (weights[i] <= 0) {
                throw new IllegalArgumentException("Item weight must be positive (index " + i + ").");
            }
            order[i] = i;
        }
        Arrays.sort(order, (a, b) -> Double.compare(
                (double) values[b] / weights[b],
                (double) values[a] / weights[a]));

        double totalValue = 0.0;
        int remaining = capacity;
        for (int idx : order) {
            if (remaining == 0) {
                break;
            }
            if (weights[idx] <= remaining) {
                totalValue += values[idx];
                remaining -= weights[idx];
            } else {
                totalValue += values[idx] * ((double) remaining / weights[idx]);
                remaining = 0;
            }
        }
        return totalValue;
    }

    /**
     * Builds a Huffman Tree using a min-heap and returns prefix-free binary codes
     * for each character. Single-character inputs receive code {@code "0"}.
     *
     * <p>Time Complexity: O(n log n), Space Complexity: O(n)
     *
     * @param chars characters
     * @param freqs corresponding positive frequencies
     * @return map of character to Huffman binary code
     */
    public static Map<Character, String> huffmanCoding(char[] chars, int[] freqs) {
        Map<Character, String> codes = new TreeMap<>();
        if (chars == null || freqs == null || chars.length == 0 || chars.length != freqs.length) {
            return codes;
        }
        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        for (int i = 0; i < chars.length; i++) {
            pq.offer(new HuffmanNode(chars[i], freqs[i], null, null));
        }
        if (pq.size() == 1) {
            codes.put(pq.poll().ch, "0");
            return codes;
        }
        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            pq.offer(new HuffmanNode('\0', left.freq + right.freq, left, right));
        }
        buildHuffmanCodes(pq.poll(), "", codes);
        return codes;
    }

    private static void buildHuffmanCodes(HuffmanNode node, String prefix, Map<Character, String> codes) {
        if (node == null) {
            return;
        }
        if (node.isLeaf()) {
            codes.put(node.ch, prefix);
            return;
        }
        buildHuffmanCodes(node.left, prefix + "0", codes);
        buildHuffmanCodes(node.right, prefix + "1", codes);
    }

    /**
     * Computes the minimum number of railway platforms needed so no train waits,
     * using sorted arrival/departure arrays and a two-pointer sweep.
     *
     * <p>Time Complexity: O(n log n), Space Complexity: O(n)
     *
     * @param arrival   train arrival times
     * @param departure train departure times
     * @return minimum simultaneous platforms required
     */
    public static int minimumPlatforms(int[] arrival, int[] departure) {
        if (arrival == null || departure == null || arrival.length == 0 || arrival.length != departure.length) {
            return 0;
        }
        int[] arr = arrival.clone();
        int[] dep = departure.clone();
        Arrays.sort(arr);
        Arrays.sort(dep);

        int n = arr.length;
        int i = 0;
        int j = 0;
        int active = 0;
        int maxPlatforms = 0;

        while (i < n && j < n) {
            if (arr[i] <= dep[j]) {
                active++;
                maxPlatforms = Math.max(maxPlatforms, active);
                i++;
            } else {
                active--;
                j++;
            }
        }
        return maxPlatforms;
    }

    /**
     * Computes the maximum number of trains that can be accommodated across {@code platforms}
     * independent platforms. Each train entry is {@code {arrival, departure, platform (1..platforms)}}.
     *
     * <p>Time Complexity: O(n log n), Space Complexity: O(n)
     *
     * @param trains    2D array of {@code {arrival, departure, platform}}
     * @param platforms total number of platforms ({@code >= 1})
     * @return maximum number of trains that can stop
     */
    public static int maximumTrains(int[][] trains, int platforms) {
        if (trains == null || trains.length == 0 || platforms <= 0) {
            return 0;
        }
        List<List<int[]>> perPlatform = new ArrayList<>(platforms + 1);
        for (int p = 0; p <= platforms; p++) {
            perPlatform.add(new ArrayList<>());
        }
        for (int[] t : trains) {
            if (t != null && t.length >= 3 && t[2] >= 1 && t[2] <= platforms) {
                perPlatform.get(t[2]).add(new int[]{t[0], t[1]});
            }
        }

        int total = 0;
        for (int p = 1; p <= platforms; p++) {
            List<int[]> list = perPlatform.get(p);
            list.sort((a, b) -> Integer.compare(a[1], b[1]));
            int lastDep = Integer.MIN_VALUE;
            for (int[] t : list) {
                if (t[0] >= lastDep) {
                    total++;
                    lastDep = t[1];
                }
            }
        }
        return total;
    }

    /**
     * Schedules unit-time jobs with deadlines and profits to maximize total profit.
     * Skips jobs with {@code deadline <= 0}.
     *
     * <p>Time Complexity: O(n log n + n * maxDeadline), Space Complexity: O(maxDeadline)
     *
     * @param ids       job identifiers
     * @param deadlines job deadlines (1-based)
     * @param profits   job profits
     * @return {@link JobResult} containing scheduled job IDs and total profit
     */
    public static JobResult jobSequencing(char[] ids, int[] deadlines, int[] profits) {
        if (ids == null || deadlines == null || profits == null
                || ids.length == 0 || ids.length != deadlines.length || ids.length != profits.length) {
            return new JobResult(new ArrayList<>(), 0);
        }
        int n = ids.length;
        Integer[] order = new Integer[n];
        int maxDeadline = 0;
        for (int i = 0; i < n; i++) {
            order[i] = i;
            if (deadlines[i] > maxDeadline) {
                maxDeadline = deadlines[i];
            }
        }
        if (maxDeadline <= 0) {
            return new JobResult(new ArrayList<>(), 0);
        }
        Arrays.sort(order, (a, b) -> Integer.compare(profits[b], profits[a]));

        char[] slots = new char[maxDeadline + 1];
        boolean[] occupied = new boolean[maxDeadline + 1];
        int totalProfit = 0;

        for (int idx : order) {
            int d = deadlines[idx];
            if (d <= 0) {
                continue;
            }
            for (int slot = Math.min(maxDeadline, d); slot >= 1; slot--) {
                if (!occupied[slot]) {
                    occupied[slot] = true;
                    slots[slot] = ids[idx];
                    totalProfit += profits[idx];
                    break;
                }
            }
        }

        List<Character> scheduled = new ArrayList<>();
        for (int s = 1; s <= maxDeadline; s++) {
            if (occupied[s]) {
                scheduled.add(slots[s]);
            }
        }
        return new JobResult(scheduled, totalProfit);
    }

    /**
     * Computes the minimum total cost to connect {@code n} ropes into one rope
     * using a min-heap ({@code PriorityQueue<Long>}).
     *
     * <p>Time Complexity: O(n log n), Space Complexity: O(n)
     *
     * @param ropes rope lengths
     * @return minimum total connection cost ({@code 0} if {@code <= 1} rope)
     */
    public static long minCostConnectRopes(int[] ropes) {
        if (ropes == null || ropes.length <= 1) {
            return 0L;
        }
        PriorityQueue<Long> pq = new PriorityQueue<>();
        for (int r : ropes) {
            pq.offer((long) r);
        }
        long totalCost = 0L;
        while (pq.size() > 1) {
            long first = pq.poll();
            long second = pq.poll();
            long combined = first + second;
            totalCost += combined;
            pq.offer(combined);
        }
        return totalCost;
    }

    /**
     * Computes the maximum number of stocks that can be bought given daily {@code prices}
     * (where at most {@code i + 1} stocks may be bought on day {@code i}) and {@code budget}.
     *
     * <p>Time Complexity: O(n log n), Space Complexity: O(n)
     *
     * @param prices daily stock prices
     * @param budget available budget
     * @return maximum total stocks bought
     */
    public static int buyMaximumStocks(int[] prices, int budget) {
        if (budget <= 0 || prices == null || prices.length == 0) {
            return 0;
        }
        int n = prices.length;
        int[][] stocks = new int[n][2];
        for (int i = 0; i < n; i++) {
            stocks[i][0] = prices[i];
            stocks[i][1] = i + 1;
        }
        Arrays.sort(stocks, (a, b) -> Integer.compare(a[0], b[0]));

        int remaining = budget;
        int bought = 0;
        for (int[] s : stocks) {
            int price = s[0];
            int maxAllowed = s[1];
            if (price <= 0) {
                bought += maxAllowed;
                continue;
            }
            int canBuy = Math.min(maxAllowed, remaining / price);
            bought += canBuy;
            remaining -= canBuy * price;
        }
        return bought;
    }

    /**
     * Finds the smallest subset of {@code arr} whose sum strictly exceeds the sum
     * of all remaining elements.
     *
     * <p>Time Complexity: O(n log n), Space Complexity: O(n)
     *
     * @param arr input integers
     * @return elements in the smallest dominating subset
     */
    public static List<Integer> smallestSubsetGreaterSum(int[] arr) {
        List<Integer> subset = new ArrayList<>();
        if (arr == null || arr.length == 0) {
            return subset;
        }
        int[] sorted = arr.clone();
        Arrays.sort(sorted);

        long totalSum = 0L;
        for (int v : sorted) {
            totalSum += v;
        }

        long chosenSum = 0L;
        for (int i = sorted.length - 1; i >= 0; i--) {
            chosenSum += sorted[i];
            subset.add(sorted[i]);
            if (chosenSum > totalSum - chosenSum) {
                break;
            }
        }
        return subset;
    }
}
