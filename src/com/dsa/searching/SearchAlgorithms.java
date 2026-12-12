package com.dsa.searching;

/**
 * Pure-Java implementations of 6 classic Searching Algorithms built from scratch
 * without using {@code Arrays.binarySearch} or {@code Arrays.sort}.
 */
public final class SearchAlgorithms {

    private SearchAlgorithms() {
    }

    /**
     * Scans {@code arr} sequentially from index {@code 0} to {@code n - 1}.
     * Works on both unsorted and sorted arrays.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param arr    input array
     * @param target value to find
     * @return 0-based index of first match, or {@code -1} if not found
     */
    public static int linearSearch(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == target) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Searches a sorted array by jumping ahead in fixed blocks of size {@code floor(sqrt(n))}
     * and then scanning linearly within the candidate block.
     *
     * <p>Time Complexity: O(sqrt(n)), Space Complexity: O(1)
     *
     * @param arr    sorted input array (ascending)
     * @param target value to find
     * @return 0-based index of {@code target}, or {@code -1} if not found
     */
    public static int jumpSearch(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        int n = arr.length;
        int step = Math.max(1, (int) Math.floor(Math.sqrt(n)));
        int prev = 0;
        int curr = step;

        while (curr < n && arr[curr - 1] < target) {
            prev = curr;
            curr += step;
        }

        int limit = Math.min(curr, n);
        for (int i = prev; i < limit; i++) {
            if (arr[i] == target) {
                return i;
            }
            if (arr[i] > target) {
                break;
            }
        }
        return -1;
    }

    /**
     * Searches a sorted array using iterative binary search.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param arr    sorted input array (ascending)
     * @param target value to find
     * @return 0-based index of {@code target}, or {@code -1} if not found
     */
    public static int binarySearch(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        return binarySearchRange(arr, 0, arr.length - 1, target);
    }

    /**
     * Iterative binary search restricted to {@code [low, high]} using overflow-safe midpoint calculation.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param arr    sorted input array (ascending)
     * @param low    inclusive lower index
     * @param high   inclusive upper index
     * @param target value to find
     * @return 0-based index of {@code target}, or {@code -1} if not found
     */
    public static int binarySearchRange(int[] arr, int low, int high, int target) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        int left = Math.max(0, low);
        int right = Math.min(arr.length - 1, high);

        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (arr[mid] == target) {
                return mid;
            }
            if (arr[mid] < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return -1;
    }

    /**
     * Searches a sorted, uniformly distributed array by estimating the probe position
     * linearly. Guards against integer overflow and division by zero when {@code arr[high] == arr[low]}.
     *
     * <p>Time Complexity: O(log log n) average, O(n) worst; Space Complexity: O(1)
     *
     * @param arr    sorted input array (ascending)
     * @param target value to find
     * @return 0-based index of {@code target}, or {@code -1} if not found
     */
    public static int interpolationSearch(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        int low = 0;
        int high = arr.length - 1;

        while (low <= high && target >= arr[low] && target <= arr[high]) {
            if (arr[high] == arr[low]) {
                return arr[low] == target ? low : -1;
            }
            int pos = low + (int) (((long) (target - arr[low]) * (high - low)) / (arr[high] - arr[low]));
            if (arr[pos] == target) {
                return pos;
            }
            if (arr[pos] < target) {
                low = pos + 1;
            } else {
                high = pos - 1;
            }
        }
        return -1;
    }

    /**
     * Searches a sorted array by exponentially doubling the upper bound ({@code 1, 2, 4, 8...})
     * and then running bounded binary search on {@code [i / 2, min(i, n - 1)]}.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param arr    sorted input array (ascending)
     * @param target value to find
     * @return 0-based index of {@code target}, or {@code -1} if not found
     */
    public static int exponentialSearch(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        if (arr[0] == target) {
            return 0;
        }
        int n = arr.length;
        int i = 1;
        while (i < n && arr[i] <= target) {
            i *= 2;
        }
        return binarySearchRange(arr, i / 2, Math.min(i, n - 1), target);
    }

    /**
     * Searches a sorted array iteratively by splitting {@code [low, high]} into three
     * segments at {@code mid1} and {@code mid2}.
     *
     * <p>Time Complexity: O(log3 n), Space Complexity: O(1)
     *
     * @param arr    sorted input array (ascending)
     * @param target value to find
     * @return 0-based index of {@code target}, or {@code -1} if not found
     */
    public static int ternarySearch(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int third = (high - low) / 3;
            int mid1 = low + third;
            int mid2 = high - third;

            if (arr[mid1] == target) {
                return mid1;
            }
            if (arr[mid2] == target) {
                return mid2;
            }
            if (target < arr[mid1]) {
                high = mid1 - 1;
            } else if (target > arr[mid2]) {
                low = mid2 + 1;
            } else {
                low = mid1 + 1;
                high = mid2 - 1;
            }
        }
        return -1;
    }

    /**
     * Checks whether {@code arr} is sorted in non-decreasing (ascending) order.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param arr array to validate
     * @return {@code true} if sorted ascending (or length {@code <= 1})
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

    /**
     * Returns a sorted copy of {@code arr} using insertion sort without {@code Arrays.sort}.
     *
     * <p>Time Complexity: O(n^2), Space Complexity: O(n)
     *
     * @param arr source array
     * @return newly allocated sorted array
     */
    public static int[] sortCopy(int[] arr) {
        if (arr == null) {
            return new int[0];
        }
        int[] copy = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            copy[i] = arr[i];
        }
        for (int i = 1; i < copy.length; i++) {
            int key = copy[i];
            int j = i - 1;
            while (j >= 0 && copy[j] > key) {
                copy[j + 1] = copy[j];
                j--;
            }
            copy[j + 1] = key;
        }
        return copy;
    }
}
