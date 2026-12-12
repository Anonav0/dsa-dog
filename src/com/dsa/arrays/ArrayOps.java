package com.dsa.arrays;

import java.util.function.IntPredicate;

/**
 * Pure-Java, zero-dependency array operations implemented from scratch
 * without using {@code java.util.ArrayList}, {@code Arrays.copyOf}, or {@code System.arraycopy}.
 */
public final class ArrayOps {

    private ArrayOps() {
    }

    /**
     * Creates a new array containing a manual copy of the given elements.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param elements initial elements
     * @return newly allocated array
     * @throws IllegalArgumentException if {@code elements} is null
     */
    public static int[] createArray(int... elements) {
        if (elements == null) {
            throw new IllegalArgumentException("Elements array cannot be null.");
        }
        int[] copy = new int[elements.length];
        for (int i = 0; i < elements.length; i++) {
            copy[i] = elements[i];
        }
        return copy;
    }

    /**
     * Creates a new array of the given size filled with {@code defaultValue}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param size         number of elements (must be {@code >= 0})
     * @param defaultValue value assigned to every index
     * @return newly allocated and initialized array
     * @throws IllegalArgumentException if {@code size < 0}
     */
    public static int[] createArray(int size, int defaultValue) {
        if (size < 0) {
            throw new IllegalArgumentException("Array size cannot be negative: " + size);
        }
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = defaultValue;
        }
        return arr;
    }

    /**
     * Prints each index-value pair in the array to standard output.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param arr array to iterate
     * @throws IllegalArgumentException if {@code arr} is null
     */
    public static void iterate(int[] arr) {
        requireNonNull(arr, "arr");
        if (arr.length == 0) {
            System.out.println("  (empty array)");
            return;
        }
        for (int i = 0; i < arr.length; i++) {
            System.out.println("  [" + i + "] = " + arr[i]);
        }
    }

    /**
     * Returns the element at {@code index}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param arr   source array
     * @param index zero-based index
     * @return element at {@code index}
     * @throws IllegalArgumentException  if {@code arr} is null
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= arr.length}
     */
    public static int get(int[] arr, int index) {
        requireNonNull(arr, "arr");
        checkElementIndex(arr, index);
        return arr[index];
    }

    /**
     * Searches for {@code target} sequentially and returns its first index, or {@code -1} if absent.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param arr    array to search
     * @param target value to find
     * @return first matching index, or {@code -1} if not found
     * @throws IllegalArgumentException if {@code arr} is null
     */
    public static int linearSearch(int[] arr, int target) {
        requireNonNull(arr, "arr");
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == target) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns a new array with {@code value} inserted at {@code index} (0 to {@code arr.length}).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr   source array
     * @param index insertion position ({@code 0 <= index <= arr.length})
     * @param value element to insert
     * @return new array of length {@code arr.length + 1}
     * @throws IllegalArgumentException  if {@code arr} is null
     * @throws IndexOutOfBoundsException if {@code index < 0 || index > arr.length}
     */
    public static int[] insertAt(int[] arr, int index, int value) {
        requireNonNull(arr, "arr");
        checkInsertIndex(arr, index);

        int[] result = new int[arr.length + 1];
        for (int i = 0; i < index; i++) {
            result[i] = arr[i];
        }
        result[index] = value;
        for (int i = index; i < arr.length; i++) {
            result[i + 1] = arr[i];
        }
        return result;
    }

    /**
     * Returns a new array with all {@code values} inserted starting at {@code index}.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param arr    source array of length {@code n}
     * @param index  insertion position ({@code 0 <= index <= arr.length})
     * @param values elements to insert of length {@code m}
     * @return new array of length {@code n + m}
     * @throws IllegalArgumentException  if {@code arr} or {@code values} is null
     * @throws IndexOutOfBoundsException if {@code index < 0 || index > arr.length}
     */
    public static int[] insertMultipleAt(int[] arr, int index, int[] values) {
        requireNonNull(arr, "arr");
        requireNonNull(values, "values");
        checkInsertIndex(arr, index);

        int[] result = new int[arr.length + values.length];
        for (int i = 0; i < index; i++) {
            result[i] = arr[i];
        }
        for (int i = 0; i < values.length; i++) {
            result[index + i] = values[i];
        }
        for (int i = index; i < arr.length; i++) {
            result[i + values.length] = arr[i];
        }
        return result;
    }

    /**
     * Returns a new array with the element at {@code index} removed.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr   source array
     * @param index index to delete ({@code 0 <= index < arr.length})
     * @return new array of length {@code arr.length - 1}
     * @throws IllegalArgumentException  if {@code arr} is null
     * @throws IndexOutOfBoundsException if array is empty or {@code index} is out of bounds
     */
    public static int[] deleteAt(int[] arr, int index) {
        requireNonNull(arr, "arr");
        checkElementIndex(arr, index);

        int[] result = new int[arr.length - 1];
        for (int i = 0; i < index; i++) {
            result[i] = arr[i];
        }
        for (int i = index + 1; i < arr.length; i++) {
            result[i - 1] = arr[i];
        }
        return result;
    }

    /**
     * Returns a new array with <strong>all occurrences</strong> of {@code value} removed.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr   source array
     * @param value value to remove
     * @return new array excluding all occurrences of {@code value}
     * @throws IllegalArgumentException if {@code arr} is null
     */
    public static int[] deleteByValue(int[] arr, int value) {
        requireNonNull(arr, "arr");
        int removeCount = 0;
        for (int item : arr) {
            if (item == value) {
                removeCount++;
            }
        }
        int[] result = new int[arr.length - removeCount];
        int writeIdx = 0;
        for (int item : arr) {
            if (item != value) {
                result[writeIdx++] = item;
            }
        }
        return result;
    }

    /**
     * Returns a new array containing only elements that satisfy {@code predicate}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr       source array
     * @param predicate condition each kept element must satisfy
     * @return filtered array preserving relative order
     * @throws IllegalArgumentException if {@code arr} or {@code predicate} is null
     */
    public static int[] filter(int[] arr, IntPredicate predicate) {
        requireNonNull(arr, "arr");
        if (predicate == null) {
            throw new IllegalArgumentException("Predicate cannot be null.");
        }
        int matchCount = 0;
        for (int item : arr) {
            if (predicate.test(item)) {
                matchCount++;
            }
        }
        int[] result = new int[matchCount];
        int writeIdx = 0;
        for (int item : arr) {
            if (predicate.test(item)) {
                result[writeIdx++] = item;
            }
        }
        return result;
    }

    /**
     * Returns a new sub-array spanning {@code [startIndex, endIndex)}
     * ({@code startIndex} inclusive, {@code endIndex} exclusive).
     *
     * <p>Time Complexity: O(k) where {@code k = endIndex - startIndex}, Space Complexity: O(k)
     *
     * @param arr        source array
     * @param startIndex inclusive start index
     * @param endIndex   exclusive end index
     * @return sub-array slice
     * @throws IllegalArgumentException  if {@code arr} is null
     * @throws IndexOutOfBoundsException if {@code startIndex < 0 || endIndex > arr.length || startIndex > endIndex}
     */
    public static int[] subArray(int[] arr, int startIndex, int endIndex) {
        requireNonNull(arr, "arr");
        if (startIndex < 0 || endIndex > arr.length || startIndex > endIndex) {
            throw new IndexOutOfBoundsException(
                    "Invalid sub-array range [" + startIndex + ", " + endIndex + ") for length " + arr.length);
        }
        int[] result = new int[endIndex - startIndex];
        for (int i = startIndex; i < endIndex; i++) {
            result[i - startIndex] = arr[i];
        }
        return result;
    }

    /**
     * Concatenates {@code arr1} followed by {@code arr2} into a new array.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param arr1 first array of length {@code n}
     * @param arr2 second array of length {@code m}
     * @return concatenated array
     * @throws IllegalArgumentException if either array is null
     */
    public static int[] merge(int[] arr1, int[] arr2) {
        requireNonNull(arr1, "arr1");
        requireNonNull(arr2, "arr2");

        int[] result = new int[arr1.length + arr2.length];
        for (int i = 0; i < arr1.length; i++) {
            result[i] = arr1[i];
        }
        for (int i = 0; i < arr2.length; i++) {
            result[arr1.length + i] = arr2[i];
        }
        return result;
    }

    /**
     * Merges two sorted (non-decreasing) arrays using the two-pointer technique.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param arr1 first sorted array of length {@code n}
     * @param arr2 second sorted array of length {@code m}
     * @return merged sorted array
     * @throws IllegalArgumentException if either array is null
     */
    public static int[] mergeSorted(int[] arr1, int[] arr2) {
        requireNonNull(arr1, "arr1");
        requireNonNull(arr2, "arr2");

        int[] result = new int[arr1.length + arr2.length];
        int i = 0;
        int j = 0;
        int k = 0;

        while (i < arr1.length && j < arr2.length) {
            if (arr1[i] <= arr2[j]) {
                result[k++] = arr1[i++];
            } else {
                result[k++] = arr2[j++];
            }
        }
        while (i < arr1.length) {
            result[k++] = arr1[i++];
        }
        while (j < arr2.length) {
            result[k++] = arr2[j++];
        }
        return result;
    }

    /**
     * Reverses {@code arr} in-place using two pointers.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param arr array to reverse in-place
     * @throws IllegalArgumentException if {@code arr} is null
     */
    public static void reverse(int[] arr) {
        requireNonNull(arr, "arr");
        if (arr.length <= 1) {
            return;
        }
        reverseRange(arr, 0, arr.length - 1);
    }

    /**
     * Rotates {@code arr} left by {@code k} positions in-place using the 3-step reversal algorithm.
     * Handles {@code k >= arr.length} and negative {@code k} (equivalent to right rotation).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param arr array to rotate in-place
     * @param k   number of positions to rotate left
     * @throws IllegalArgumentException if {@code arr} is null
     */
    public static void rotateLeft(int[] arr, int k) {
        requireNonNull(arr, "arr");
        int n = arr.length;
        if (n <= 1) {
            return;
        }
        int shift = ((k % n) + n) % n;
        if (shift == 0) {
            return;
        }
        reverseRange(arr, 0, shift - 1);
        reverseRange(arr, shift, n - 1);
        reverseRange(arr, 0, n - 1);
    }

    /**
     * Rotates {@code arr} right by {@code k} positions in-place using the 3-step reversal algorithm.
     * Handles {@code k >= arr.length} and negative {@code k} (equivalent to left rotation).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param arr array to rotate in-place
     * @param k   number of positions to rotate right
     * @throws IllegalArgumentException if {@code arr} is null
     */
    public static void rotateRight(int[] arr, int k) {
        requireNonNull(arr, "arr");
        int n = arr.length;
        if (n <= 1) {
            return;
        }
        int shift = ((k % n) + n) % n;
        if (shift == 0) {
            return;
        }
        reverseRange(arr, 0, n - 1);
        reverseRange(arr, 0, shift - 1);
        reverseRange(arr, shift, n - 1);
    }

    /**
     * Formats an array as {@code [e0, e1, ...]} without using {@code java.util.Arrays}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr array to format (may be null)
     * @return formatted string representation
     */
    public static String format(int[] arr) {
        if (arr == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(arr[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    private static void reverseRange(int[] arr, int left, int right) {
        while (left < right) {
            int temp = arr[left];
            arr[left] = arr[right];
            arr[right] = temp;
            left++;
            right--;
        }
    }

    private static void requireNonNull(int[] arr, String name) {
        if (arr == null) {
            throw new IllegalArgumentException("Array '" + name + "' cannot be null.");
        }
    }

    private static void checkElementIndex(int[] arr, int index) {
        if (arr.length == 0) {
            throw new IndexOutOfBoundsException("Array is empty; no valid index exists (requested " + index + ").");
        }
        if (index < 0 || index >= arr.length) {
            throw new IndexOutOfBoundsException(
                    "Index " + index + " out of bounds for length " + arr.length + ".");
        }
    }

    private static void checkInsertIndex(int[] arr, int index) {
        if (index < 0 || index > arr.length) {
            throw new IndexOutOfBoundsException(
                    "Insertion index " + index + " out of bounds for length " + arr.length + ".");
        }
    }
}
