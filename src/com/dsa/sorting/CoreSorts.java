package com.dsa.sorting;

/**
 * Pure-Java implementations of the 5 Core Sorting Algorithms built from scratch
 * without {@code Arrays.sort} or {@code Collections.sort}. All methods sort {@code arr}
 * in-place in ascending order.
 */
public final class CoreSorts {

    private CoreSorts() {
    }

    /**
     * Sorts {@code arr} in-place using optimized Bubble Sort with an early-exit
     * {@code swapped} flag when the array becomes sorted mid-pass.
     *
     * <p>Time Complexity: O(n) best, O(n^2) average/worst; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void bubbleSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (arr[j] > arr[j + 1]) {
                    swap(arr, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using Selection Sort by repeatedly selecting the
     * minimum element from the unsorted suffix and swapping it into place.
     *
     * <p>Time Complexity: O(n^2) best/average/worst; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void selectionSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (arr[j] < arr[minIdx]) {
                    minIdx = j;
                }
            }
            if (minIdx != i) {
                swap(arr, i, minIdx);
            }
        }
    }

    /**
     * Sorts {@code arr} in-place using Insertion Sort by shifting larger elements
     * to the right to insert each key into the sorted prefix.
     *
     * <p>Time Complexity: O(n) best, O(n^2) average/worst; Space Complexity: O(1)
     *
     * @param arr array to sort in-place
     */
    public static void insertionSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    /**
     * Sorts {@code arr} in-place using recursive divide-and-conquer Merge Sort.
     *
     * <p>Time Complexity: O(n log n) best/average/worst; Space Complexity: O(n)
     *
     * @param arr array to sort in-place
     */
    public static void mergeSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        mergeSortRange(arr, 0, arr.length - 1);
    }

    private static void mergeSortRange(int[] arr, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSortRange(arr, left, mid);
        mergeSortRange(arr, mid + 1, right);
        merge(arr, left, mid, right);
    }

    private static void merge(int[] arr, int left, int mid, int right) {
        int leftLen = mid - left + 1;
        int rightLen = right - mid;

        int[] leftArr = new int[leftLen];
        int[] rightArr = new int[rightLen];
        for (int i = 0; i < leftLen; i++) {
            leftArr[i] = arr[left + i];
        }
        for (int j = 0; j < rightLen; j++) {
            rightArr[j] = arr[mid + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;
        while (i < leftLen && j < rightLen) {
            if (leftArr[i] <= rightArr[j]) {
                arr[k++] = leftArr[i++];
            } else {
                arr[k++] = rightArr[j++];
            }
        }
        while (i < leftLen) {
            arr[k++] = leftArr[i++];
        }
        while (j < rightLen) {
            arr[k++] = rightArr[j++];
        }
    }

    /**
     * Sorts {@code arr} in-place using Quick Sort with median-of-three pivot selection
     * and Lomuto partitioning to avoid worst-case behavior on sorted inputs.
     *
     * <p>Time Complexity: O(n log n) average, O(n^2) worst; Space Complexity: O(log n) stack
     *
     * @param arr array to sort in-place
     */
    public static void quickSort(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        quickSortRange(arr, 0, arr.length - 1);
    }

    private static void quickSortRange(int[] arr, int low, int high) {
        if (low >= high) {
            return;
        }
        int pivotIndex = partitionMedianOfThree(arr, low, high);
        quickSortRange(arr, low, pivotIndex - 1);
        quickSortRange(arr, pivotIndex + 1, high);
    }

    private static int partitionMedianOfThree(int[] arr, int low, int high) {
        int mid = low + (high - low) / 2;
        if (arr[mid] < arr[low]) {
            swap(arr, low, mid);
        }
        if (arr[high] < arr[low]) {
            swap(arr, low, high);
        }
        if (arr[mid] < arr[high]) {
            swap(arr, mid, high);
        }
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, high);
        return i + 1;
    }

    private static void swap(int[] arr, int i, int j) {
        if (i != j) {
            int temp = arr[i];
            arr[i] = arr[j];
            arr[j] = temp;
        }
    }
}
