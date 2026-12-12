package com.dsa.sorting;

/**
 * Pure-Java implementations of 10 Classical, Distribution, and Hybrid Sorting Algorithms
 * built from scratch without {@code Arrays.sort} or {@code Collections.sort}.
 * All methods sort {@code arr} in-place in ascending order.
 */
public final class AdvancedSorts {

    private AdvancedSorts() {
    }

    /**
     * Sorts {@code arr} in-place using Binary Insertion Sort, locating each insertion
     * index via binary search and shifting elements right.
     *
     * <p>Time Complexity: O(n^2) shifts, O(n log n) comparisons; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void binaryInsertionSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int low = 0;
            int high = i - 1;
            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (arr[mid] <= key) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
            for (int j = i - 1; j >= low; j--) {
                arr[j + 1] = arr[j];
            }
            arr[low] = key;
        }
    }

    /**
     * Sorts {@code arr} in-place using 3-Way Merge Sort, recursively splitting into
     * three roughly equal segments and merging all three sorted subarrays.
     *
     * <p>Time Complexity: O(n log3 n); Space Complexity: O(n)
     *
     * @param arr array to sort in-place
     */
    public static void threeWayMergeSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int[] aux = new int[arr.length];
        threeWayMergeSortRange(arr, aux, 0, arr.length - 1);
    }

    private static void threeWayMergeSortRange(int[] arr, int[] aux, int left, int right) {
        if (left >= right) {
            return;
        }
        int third = (right - left) / 3;
        int mid1 = left + third;
        int mid2 = left + 2 * third + 1;
        if (mid2 > right) {
            mid2 = right;
        }

        threeWayMergeSortRange(arr, aux, left, mid1);
        if (mid1 + 1 <= mid2) {
            threeWayMergeSortRange(arr, aux, mid1 + 1, mid2);
        }
        if (mid2 + 1 <= right) {
            threeWayMergeSortRange(arr, aux, mid2 + 1, right);
        }

        mergeThree(arr, aux, left, mid1, mid2, right);
    }

    private static void mergeThree(int[] arr, int[] aux, int left, int mid1, int mid2, int right) {
        for (int k = left; k <= right; k++) {
            aux[k] = arr[k];
        }
        int i = left;
        int j = mid1 + 1;
        int k = mid2 + 1;
        int write = left;

        while (i <= mid1 || j <= mid2 || k <= right) {
            int minVal = Integer.MAX_VALUE;
            int source = 0;

            if (i <= mid1 && aux[i] <= minVal) {
                minVal = aux[i];
                source = 1;
            }
            if (j <= mid2 && (source == 0 || aux[j] < minVal)) {
                minVal = aux[j];
                source = 2;
            }
            if (k <= right && (source == 0 || aux[k] < minVal)) {
                minVal = aux[k];
                source = 3;
            }

            arr[write++] = minVal;
            if (source == 1) {
                i++;
            } else if (source == 2) {
                j++;
            } else {
                k++;
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using 3-Way Quick Sort (Dutch National Flag partitioning)
     * to handle duplicate-heavy arrays efficiently.
     *
     * <p>Time Complexity: O(n) best (all equal), O(n log n) average, O(n^2) worst; Space Complexity: O(log n) stack
     *
     * @param arr array to sort in-place
     */
    public static void threeWayQuickSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        threeWayQuickSortRange(arr, 0, arr.length - 1);
    }

    private static void threeWayQuickSortRange(int[] arr, int low, int high) {
        if (low >= high) {
            return;
        }
        int mid = low + (high - low) / 2;
        swap(arr, low, mid);
        int pivot = arr[low];

        int lt = low;
        int i = low + 1;
        int gt = high;

        while (i <= gt) {
            if (arr[i] < pivot) {
                swap(arr, lt++, i++);
            } else if (arr[i] > pivot) {
                swap(arr, i, gt--);
            } else {
                i++;
            }
        }

        threeWayQuickSortRange(arr, low, lt - 1);
        threeWayQuickSortRange(arr, gt + 1, high);
    }

    /**
     * Sorts {@code arr} in-place using stable Counting Sort with {@code min} offset
     * normalization so negative numbers are supported cleanly.
     *
     * <p>Time Complexity: O(n + k) where {@code k = max - min + 1}; Space Complexity: O(n + k)
     *
     * @param arr array to sort in-place
     */
    public static void countingSort(int[] arr) {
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
        if (rangeLong > Integer.MAX_VALUE - 8) {
            throw new IllegalArgumentException("Value range too large for Counting Sort: " + rangeLong);
        }
        int range = (int) rangeLong;
        int[] count = new int[range];
        int[] output = new int[arr.length];

        for (int value : arr) {
            count[value - min]++;
        }
        for (int i = 1; i < range; i++) {
            count[i] += count[i - 1];
        }
        for (int i = arr.length - 1; i >= 0; i--) {
            int val = arr[i];
            int pos = --count[val - min];
            output[pos] = val;
        }
        for (int i = 0; i < arr.length; i++) {
            arr[i] = output[i];
        }
    }

    /**
     * Sorts {@code arr} in-place using LSD base-10 Radix Sort.
     * Supports negative numbers by separating negative and non-negative values,
     * sorting magnitudes, reversing negatives, and recombining.
     *
     * <p>Time Complexity: O(d * (n + 10)); Space Complexity: O(n)
     *
     * @param arr array to sort in-place
     */
    public static void radixSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int negCount = 0;
        for (int v : arr) {
            if (v < 0) {
                negCount++;
            }
        }
        int posCount = arr.length - negCount;
        long[] negatives = new long[negCount];
        long[] positives = new long[posCount];
        int ni = 0;
        int pi = 0;
        for (int v : arr) {
            if (v < 0) {
                negatives[ni++] = -((long) v);
            } else {
                positives[pi++] = v;
            }
        }

        radixSortNonNegative(negatives);
        radixSortNonNegative(positives);

        int idx = 0;
        for (int i = negCount - 1; i >= 0; i--) {
            arr[idx++] = (int) (-negatives[i]);
        }
        for (int i = 0; i < posCount; i++) {
            arr[idx++] = (int) positives[i];
        }
    }

    private static void radixSortNonNegative(long[] arr) {
        if (arr.length <= 1) {
            return;
        }
        long max = arr[0];
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > max) {
                max = arr[i];
            }
        }
        long[] output = new long[arr.length];
        for (long exp = 1; max / exp > 0; exp *= 10) {
            int[] count = new int[10];
            for (long val : arr) {
                int digit = (int) ((val / exp) % 10);
                count[digit]++;
            }
            for (int i = 1; i < 10; i++) {
                count[i] += count[i - 1];
            }
            for (int i = arr.length - 1; i >= 0; i--) {
                int digit = (int) ((arr[i] / exp) % 10);
                output[--count[digit]] = arr[i];
            }
            for (int i = 0; i < arr.length; i++) {
                arr[i] = output[i];
            }
            if (exp > Long.MAX_VALUE / 10) {
                break;
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using Bucket Sort. Normalizes integers into {@code k}
     * buckets using overflow-safe {@code long} arithmetic, insertion-sorts each bucket,
     * and writes elements back. Guards against {@code max == min}.
     *
     * <p>Time Complexity: O(n + k) average, O(n^2) worst; Space Complexity: O(n + k)
     *
     * @param arr array to sort in-place
     */
    public static void bucketSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        int min = arr[0];
        int max = arr[0];
        for (int i = 1; i < n; i++) {
            if (arr[i] < min) {
                min = arr[i];
            }
            if (arr[i] > max) {
                max = arr[i];
            }
        }
        if (max == min) {
            return;
        }

        int bucketCount = Math.max(1, (int) Math.sqrt(n));
        int[] counts = new int[bucketCount];
        long span = (long) max - (long) min;

        for (int val : arr) {
            int bIdx = (int) (((long) val - min) * (bucketCount - 1) / span);
            counts[bIdx]++;
        }

        int[][] buckets = new int[bucketCount][];
        for (int b = 0; b < bucketCount; b++) {
            buckets[b] = new int[counts[b]];
            counts[b] = 0;
        }

        for (int val : arr) {
            int bIdx = (int) (((long) val - min) * (bucketCount - 1) / span);
            buckets[bIdx][counts[bIdx]++] = val;
        }

        int write = 0;
        for (int b = 0; b < bucketCount; b++) {
            CoreSorts.insertionSort(buckets[b]);
            for (int val : buckets[b]) {
                arr[write++] = val;
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using Heap Sort by building a binary max-heap and
     * repeatedly extracting the maximum element to the end of the array.
     *
     * <p>Time Complexity: O(n log n) best/average/worst; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void heapSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(arr, n, i);
        }
        for (int i = n - 1; i > 0; i--) {
            swap(arr, 0, i);
            heapify(arr, i, 0);
        }
    }

    private static void heapify(int[] arr, int n, int i) {
        int largest = i;
        while (true) {
            int left = 2 * largest + 1;
            int right = 2 * largest + 2;
            int nextLargest = largest;

            if (left < n && arr[left] > arr[nextLargest]) {
                nextLargest = left;
            }
            if (right < n && arr[right] > arr[nextLargest]) {
                nextLargest = right;
            }
            if (nextLargest == largest) {
                break;
            }
            swap(arr, largest, nextLargest);
            largest = nextLargest;
        }
    }

    /**
     * Sorts {@code arr} in-place using Shell Sort with Knuth's gap sequence
     * ({@code 1, 4, 13, 40, ...}).
     *
     * <p>Time Complexity: O(n log n) best, ~O(n^(3/2)) worst; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void shellSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        int gap = 1;
        while (gap < n / 3) {
            gap = 3 * gap + 1;
        }
        while (gap >= 1) {
            for (int i = gap; i < n; i++) {
                int key = arr[i];
                int j = i;
                while (j >= gap && arr[j - gap] > key) {
                    arr[j] = arr[j - gap];
                    j -= gap;
                }
                arr[j] = key;
            }
            gap /= 3;
        }
    }

    /**
     * Sorts {@code arr} in-place using a hybrid Tim Sort ({@code RUN = 32}):
     * sorts small runs with insertion sort and iteratively merges adjacent runs.
     *
     * <p>Time Complexity: O(n) best, O(n log n) average/worst; Space Complexity: O(n)
     *
     * @param arr array to sort in-place
     */
    public static void timSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        final int RUN = 32;
        int n = arr.length;

        for (int start = 0; start < n; start += RUN) {
            int end = Math.min(start + RUN - 1, n - 1);
            insertionSortRange(arr, start, end);
        }

        for (int size = RUN; size < n; size *= 2) {
            for (int left = 0; left < n; left += 2 * size) {
                int mid = left + size - 1;
                if (mid >= n - 1) {
                    continue;
                }
                int right = Math.min(left + 2 * size - 1, n - 1);
                mergeRuns(arr, left, mid, right);
            }
        }
    }

    private static void insertionSortRange(int[] arr, int left, int right) {
        for (int i = left + 1; i <= right; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= left && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    private static void mergeRuns(int[] arr, int left, int mid, int right) {
        int len1 = mid - left + 1;
        int len2 = right - mid;
        int[] leftArr = new int[len1];
        int[] rightArr = new int[len2];
        for (int i = 0; i < len1; i++) {
            leftArr[i] = arr[left + i];
        }
        for (int j = 0; j < len2; j++) {
            rightArr[j] = arr[mid + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;
        while (i < len1 && j < len2) {
            if (leftArr[i] <= rightArr[j]) {
                arr[k++] = leftArr[i++];
            } else {
                arr[k++] = rightArr[j++];
            }
        }
        while (i < len1) {
            arr[k++] = leftArr[i++];
        }
        while (j < len2) {
            arr[k++] = rightArr[j++];
        }
    }

    private static class TreeNode {
        final int val;
        int count;
        TreeNode left;
        TreeNode right;

        TreeNode(int val) {
            this.val = val;
            this.count = 1;
        }
    }

    /**
     * Sorts {@code arr} in-place using Tree Sort by inserting elements into a custom
     * Binary Search Tree (tracking duplicate counts) and performing an iterative
     * in-order traversal back into {@code arr}.
     *
     * <p>Time Complexity: O(n log n) average, O(n^2) worst; Space Complexity: O(n)
     *
     * @param arr array to sort in-place
     */
    public static void treeSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        TreeNode root = new TreeNode(arr[0]);
        int nodeCount = 1;

        for (int i = 1; i < arr.length; i++) {
            int val = arr[i];
            TreeNode curr = root;
            while (true) {
                if (val == curr.val) {
                    curr.count++;
                    break;
                } else if (val < curr.val) {
                    if (curr.left == null) {
                        curr.left = new TreeNode(val);
                        nodeCount++;
                        break;
                    }
                    curr = curr.left;
                } else {
                    if (curr.right == null) {
                        curr.right = new TreeNode(val);
                        nodeCount++;
                        break;
                    }
                    curr = curr.right;
                }
            }
        }

        TreeNode[] stack = new TreeNode[nodeCount];
        int top = -1;
        TreeNode curr = root;
        int write = 0;

        while (curr != null || top >= 0) {
            while (curr != null) {
                stack[++top] = curr;
                curr = curr.left;
            }
            curr = stack[top--];
            for (int c = 0; c < curr.count; c++) {
                arr[write++] = curr.val;
            }
            curr = curr.right;
        }
    }

    private static void swap(int[] arr, int i, int j) {
        if (i != j) {
            int temp = arr[i];
            arr[i] = arr[j];
            arr[j] = temp;
        }
    }
}
