package com.dsa.sorting;

/**
 * Pure-Java implementations of 12 Specialized & Exotic Sorting Algorithms built from scratch
 * without {@code Arrays.sort} or {@code Collections.sort}. All methods sort {@code arr}
 * in-place in ascending order.
 */
public final class SpecializedSorts {

    private SpecializedSorts() {
    }

    /**
     * Sorts {@code arr} in-place using Odd-Even (Brick) Sort by alternating odd-indexed
     * and even-indexed adjacent comparisons until no swaps occur.
     *
     * <p>Time Complexity: O(n) best, O(n^2) worst; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void oddEvenSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        boolean sorted = false;
        while (!sorted) {
            sorted = true;
            for (int i = 1; i <= n - 2; i += 2) {
                if (arr[i] > arr[i + 1]) {
                    swap(arr, i, i + 1);
                    sorted = false;
                }
            }
            for (int i = 0; i <= n - 2; i += 2) {
                if (arr[i] > arr[i + 1]) {
                    swap(arr, i, i + 1);
                    sorted = false;
                }
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using Comb Sort with shrink factor {@code 1.3}.
     *
     * <p>Time Complexity: O(n log n) average, O(n^2) worst; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void combSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        int gap = n;
        boolean swapped = true;

        while (gap > 1 || swapped) {
            gap = Math.max(1, (int) (gap / 1.3));
            swapped = false;
            for (int i = 0; i + gap < n; i++) {
                if (arr[i] > arr[i + gap]) {
                    swap(arr, i, i + gap);
                    swapped = true;
                }
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using bidirectional Cocktail Shaker Sort,
     * sweeping left-to-right and right-to-left while shrinking bounds.
     *
     * <p>Time Complexity: O(n) best, O(n^2) worst; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void cocktailSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int start = 0;
        int end = arr.length - 1;
        boolean swapped = true;

        while (swapped) {
            swapped = false;
            for (int i = start; i < end; i++) {
                if (arr[i] > arr[i + 1]) {
                    swap(arr, i, i + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
            swapped = false;
            end--;
            for (int i = end - 1; i >= start; i--) {
                if (arr[i] > arr[i + 1]) {
                    swap(arr, i, i + 1);
                    swapped = true;
                }
            }
            start++;
        }
    }

    private static class CNode {
        final int val;
        CNode left;
        CNode right;

        CNode(int val) {
            this.val = val;
        }
    }

    /**
     * Sorts {@code arr} in-place using Cartesian Tree Sort: builds a Min-Cartesian Tree
     * in {@code O(n)} via a monotonic stack, then extracts the sorted sequence using an
     * internal min-heap of {@code CNode}s.
     *
     * <p>Time Complexity: O(n log n) worst, O(n) on nearly-sorted inputs; Space Complexity: O(n)
     *
     * @param arr array to sort in-place
     */
    public static void cartesianSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        CNode[] stack = new CNode[n];
        int top = -1;

        for (int value : arr) {
            CNode node = new CNode(value);
            CNode lastPopped = null;
            while (top >= 0 && stack[top].val > node.val) {
                lastPopped = stack[top--];
            }
            node.left = lastPopped;
            if (top >= 0) {
                stack[top].right = node;
            }
            stack[++top] = node;
        }
        CNode root = stack[0];

        CNode[] heap = new CNode[n];
        int heapSize = 0;
        heap[heapSize++] = root;

        int write = 0;
        while (heapSize > 0) {
            CNode minNode = heap[0];
            heap[0] = heap[--heapSize];
            heap[heapSize] = null;
            siftDownCNode(heap, heapSize, 0);

            arr[write++] = minNode.val;
            if (minNode.left != null) {
                heap[heapSize] = minNode.left;
                siftUpCNode(heap, heapSize++);
            }
            if (minNode.right != null) {
                heap[heapSize] = minNode.right;
                siftUpCNode(heap, heapSize++);
            }
        }
    }

    private static void siftUpCNode(CNode[] heap, int idx) {
        while (idx > 0) {
            int parent = (idx - 1) / 2;
            if (heap[idx].val < heap[parent].val) {
                CNode tmp = heap[idx];
                heap[idx] = heap[parent];
                heap[parent] = tmp;
                idx = parent;
            } else {
                break;
            }
        }
    }

    private static void siftDownCNode(CNode[] heap, int size, int idx) {
        while (true) {
            int left = 2 * idx + 1;
            int right = 2 * idx + 2;
            int smallest = idx;
            if (left < size && heap[left].val < heap[smallest].val) {
                smallest = left;
            }
            if (right < size && heap[right].val < heap[smallest].val) {
                smallest = right;
            }
            if (smallest == idx) {
                break;
            }
            CNode tmp = heap[idx];
            heap[idx] = heap[smallest];
            heap[smallest] = tmp;
            idx = smallest;
        }
    }

    /**
     * Sorts {@code arr} in-place using Pigeonhole Sort, mapping values into
     * {@code range = max - min + 1} holes. Guards against {@code max == min} and huge ranges.
     *
     * <p>Time Complexity: O(n + range); Space Complexity: O(range)
     *
     * @param arr array to sort in-place
     * @throws IllegalArgumentException if {@code max - min + 1} exceeds 2,000,000
     */
    public static void pigeonholeSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int min = arr[0];
        int max = arr[0];
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < min) {
                min = arr[i];
            }
            if (arr[i] > max) {
                max = arr[i];
            }
        }
        if (min == max) {
            return;
        }
        long rangeLong = (long) max - (long) min + 1;
        if (rangeLong > 2_000_000) {
            throw new IllegalArgumentException("Value range (" + rangeLong + ") too large for Pigeonhole Sort.");
        }
        int range = (int) rangeLong;
        int[] holes = new int[range];
        for (int val : arr) {
            holes[val - min]++;
        }
        int idx = 0;
        for (int h = 0; h < range; h++) {
            while (holes[h]-- > 0) {
                arr[idx++] = min + h;
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using Cycle Sort, minimizing the total number of
     * memory writes.
     *
     * <p>Time Complexity: O(n^2); Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void cycleSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        for (int cycleStart = 0; cycleStart <= n - 2; cycleStart++) {
            int item = arr[cycleStart];
            int pos = cycleStart;
            for (int i = cycleStart + 1; i < n; i++) {
                if (arr[i] < item) {
                    pos++;
                }
            }
            if (pos == cycleStart) {
                continue;
            }
            while (item == arr[pos]) {
                pos++;
            }
            if (pos != cycleStart) {
                int temp = item;
                item = arr[pos];
                arr[pos] = temp;
            }
            while (pos != cycleStart) {
                pos = cycleStart;
                for (int i = cycleStart + 1; i < n; i++) {
                    if (arr[i] < item) {
                        pos++;
                    }
                }
                while (item == arr[pos]) {
                    pos++;
                }
                if (item != arr[pos]) {
                    int temp = item;
                    item = arr[pos];
                    arr[pos] = temp;
                }
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using Strand Sort by repeatedly extracting increasing
     * sublists ("strands") and merging them into the sorted result.
     *
     * <p>Time Complexity: O(n) best, O(n^2) worst; Space Complexity: O(n)
     *
     * @param arr array to sort in-place
     */
    public static void strandSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int remainingLen = arr.length;
        int[] remaining = new int[remainingLen];
        for (int i = 0; i < remainingLen; i++) {
            remaining[i] = arr[i];
        }

        int[] result = new int[0];
        while (remainingLen > 0) {
            int[] strand = new int[remainingLen];
            int strandLen = 0;
            int[] nextRemaining = new int[remainingLen];
            int nextRemLen = 0;

            strand[strandLen++] = remaining[0];
            for (int i = 1; i < remainingLen; i++) {
                if (remaining[i] >= strand[strandLen - 1]) {
                    strand[strandLen++] = remaining[i];
                } else {
                    nextRemaining[nextRemLen++] = remaining[i];
                }
            }

            result = mergeArrays(result, result.length, strand, strandLen);
            remaining = nextRemaining;
            remainingLen = nextRemLen;
        }

        for (int i = 0; i < arr.length; i++) {
            arr[i] = result[i];
        }
    }

    private static int[] mergeArrays(int[] a, int lenA, int[] b, int lenB) {
        int[] merged = new int[lenA + lenB];
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < lenA && j < lenB) {
            if (a[i] <= b[j]) {
                merged[k++] = a[i++];
            } else {
                merged[k++] = b[j++];
            }
        }
        while (i < lenA) {
            merged[k++] = a[i++];
        }
        while (j < lenB) {
            merged[k++] = b[j++];
        }
        return merged;
    }

    /**
     * Sorts {@code arr} in-place using Pancake Sort by repeatedly flipping the maximum
     * element of the unsorted prefix to index {@code 0} and then flipping it into place.
     *
     * <p>Time Complexity: O(n^2); Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void pancakeSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        for (int currSize = arr.length; currSize > 1; currSize--) {
            int maxIdx = 0;
            for (int i = 1; i < currSize; i++) {
                if (arr[i] > arr[maxIdx]) {
                    maxIdx = i;
                }
            }
            if (maxIdx != currSize - 1) {
                if (maxIdx > 0) {
                    flip(arr, maxIdx);
                }
                flip(arr, currSize - 1);
            }
        }
    }

    private static void flip(int[] arr, int k) {
        int left = 0;
        int right = k;
        while (left < right) {
            swap(arr, left++, right--);
        }
    }

    /**
     * Sorts {@code arr} in-place by deterministically generating permutations via
     * iterative Heap's algorithm until {@code arr} is sorted.
     * Capped at {@code n <= 8} to prevent factorial hangs.
     *
     * <p>Time Complexity: O(n * n!); Space Complexity: O(n)
     *
     * @param arr array to sort in-place
     * @throws IllegalArgumentException if {@code arr.length > 8}
     */
    public static void permutationSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        if (arr.length > 8) {
            throw new IllegalArgumentException(
                    "Permutation Sort is capped at n <= 8 to prevent hanging (got n=" + arr.length + ").");
        }
        if (isSorted(arr)) {
            return;
        }

        int n = arr.length;
        int[] c = new int[n];
        int i = 0;
        while (i < n) {
            if (c[i] < i) {
                if (i % 2 == 0) {
                    swap(arr, 0, i);
                } else {
                    swap(arr, c[i], i);
                }
                if (isSorted(arr)) {
                    return;
                }
                c[i]++;
                i = 0;
            } else {
                c[i] = 0;
                i++;
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using Gnome Sort, stepping forward when adjacent
     * elements are ordered and swapping backward otherwise.
     *
     * <p>Time Complexity: O(n) best, O(n^2) worst; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void gnomeSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int idx = 0;
        while (idx < arr.length) {
            if (idx == 0 || arr[idx] >= arr[idx - 1]) {
                idx++;
            } else {
                swap(arr, idx, idx - 1);
                idx--;
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using a Bitonic Sorting Network.
     * If {@code arr.length} is not a power of 2, internally pads a copy with
     * {@code Integer.MAX_VALUE} to the next power of 2, sorts it, and copies back.
     *
     * <p>Time Complexity: O(n log^2 n); Space Complexity: O(log^2 n) stack (or O(n) when padding)
     *
     * @param arr array to sort in-place
     */
    public static void bitonicSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        int pow2 = 1;
        while (pow2 < n) {
            pow2 <<= 1;
        }
        if (pow2 == n) {
            bitonicSortRec(arr, 0, n, true);
            return;
        }

        int[] padded = new int[pow2];
        for (int i = 0; i < n; i++) {
            padded[i] = arr[i];
        }
        for (int i = n; i < pow2; i++) {
            padded[i] = Integer.MAX_VALUE;
        }
        bitonicSortRec(padded, 0, pow2, true);
        for (int i = 0; i < n; i++) {
            arr[i] = padded[i];
        }
    }

    private static void bitonicSortRec(int[] a, int low, int count, boolean ascending) {
        if (count <= 1) {
            return;
        }
        int half = count / 2;
        bitonicSortRec(a, low, half, true);
        bitonicSortRec(a, low + half, half, false);
        bitonicMerge(a, low, count, ascending);
    }

    private static void bitonicMerge(int[] a, int low, int count, boolean ascending) {
        if (count <= 1) {
            return;
        }
        int half = count / 2;
        for (int i = low; i < low + half; i++) {
            if (ascending == (a[i] > a[i + half])) {
                swap(a, i, i + half);
            }
        }
        bitonicMerge(a, low, half, ascending);
        bitonicMerge(a, low + half, half, ascending);
    }

    /**
     * Sorts {@code arr} in-place using multi-threaded Sleep Sort, shifting by {@code min}
     * to support negatives. Capped at {@code arr.length <= 20} and {@code max - min <= 50}
     * ({@code 15ms} per unit) so execution finishes safely in under 1 second.
     *
     * <p>Time Complexity: O(n + range * sleepUnit) wall-clock; Space Complexity: O(n)
     *
     * @param arr array to sort in-place
     * @throws IllegalArgumentException if {@code arr.length > 20} or {@code max - min > 50}
     */
    public static void sleepSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int min = arr[0];
        int max = arr[0];
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < min) {
                min = arr[i];
            }
            if (arr[i] > max) {
                max = arr[i];
            }
        }
        if (min == max) {
            return;
        }
        long range = (long) max - (long) min;
        if (arr.length > 20 || range > 50) {
            throw new IllegalArgumentException(
                    "Sleep Sort is capped at n <= 20 and value range <= 50 (got n="
                            + arr.length + ", range=" + range + ").");
        }

        int n = arr.length;
        int[] result = new int[n];
        int[] writeIdx = {0};
        Object lock = new Object();
        Thread[] threads = new Thread[n];

        for (int i = 0; i < n; i++) {
            final int val = arr[i];
            final long delayMs = 15L * (val - min);
            threads[i] = new Thread(() -> {
                try {
                    if (delayMs > 0) {
                        Thread.sleep(delayMs);
                    }
                    synchronized (lock) {
                        result[writeIdx[0]++] = val;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        for (int i = 0; i < n; i++) {
            arr[i] = result[i];
        }
    }

    /**
     * Checks whether {@code arr} is sorted in non-decreasing order.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param arr array to check
     * @return {@code true} if sorted ascending
     */
    public static boolean isSorted(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return true;
        }
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < arr[i - 1]) {
                return false;
            }
        }
        return true;
    }

    private static void swap(int[] arr, int i, int j) {
        if (i != j) {
            int temp = arr[i];
            arr[i] = arr[j];
            arr[j] = temp;
        }
    }
}
