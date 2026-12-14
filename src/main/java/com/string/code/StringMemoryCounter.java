package com.string.code;

/**
 * Problem: Count String Objects in String Pool and Heap.
 *
 * Concepts:
 * 1. String Constant Pool
 * 2. Heap Memory
 * 3. String immutability
 * 4. Object references
 *
 * Assumption:
 * This program runs in a fresh JVM and the literals
 * are not already present in the String Pool.
 * 
 * @author Naveen K Wodeyar
 * @date 11-Dec-2026
 *
 */
public class StringMemoryCounter {

    /**
     * Entry point of the program.
     *
     * Memory Analysis:
     *
     * String firstString = "Java";
     *   -> Creates one pooled String object.
     *
     * String secondString = "Java";
     *   -> Reuses the existing pooled object.
     *
     * new String("Java");
     *   -> Creates one additional Heap String object.
     *
     * new String("Python");
     *   -> Creates one pooled object for "Python"
     *      and one additional Heap object.
     */
    public static void main(String[] args) {

        String firstString = "Java";
        String secondString = "Java";

        String thirdString = new String("Java");
        String fourthString = new String("Python");

        String fifthString = "Python";

        // String Pool contains:
        // 1. "Java"
        // 2. "Python"
        int stringPoolCount = 2;

        // Heap contains:
        // 1. new String("Java")
        // 2. new String("Python")
        int heapObjectCount = 2;

        System.out.println("String Pool Objects: "
                + stringPoolCount);

        System.out.println("Heap Objects: "
                + heapObjectCount);

        System.out.println("Total Objects: "
                + (stringPoolCount + heapObjectCount));
    }
}
