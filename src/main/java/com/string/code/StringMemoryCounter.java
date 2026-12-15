package com.string.code;

/**
 * Counts String objects created in the String Pool and Heap memory
 * in a fresh JVM where the literals are not yet pooled.
 *
 * @author Naveen K Wodeyar
 * @date 11-Dec-2026
 */
public class StringMemoryCounter {

    /**
     * Runs the String memory count example with basic input and output validation.
     *
     * @param args optional command-line arguments (unused)
     */
    public static void main(String[] args) {
        try {
            if (args == null) {
                throw new IllegalArgumentException("Arguments array cannot be null.");
            }

            // Adds "Java" to the String Pool (1 pool object).
            String firstString = "Java";

            // Reuses "Java" from the String Pool (0 new objects).
            String secondString = "Java";

            // Creates a new Heap object; "Java" is already in the pool (1 heap object).
            String thirdString = new String("Java");

            // Adds "Python" to the pool and creates a Heap object (1 pool + 1 heap).
            String fourthString = new String("Python");

            // Reuses "Python" from the String Pool (0 new objects).
            String fifthString = "Python";

            // Pooled literals: "Java", "Python"
            int stringPoolCount = 2;

            // Heap instances from `new String(...)`: "Java", "Python"
            int heapObjectCount = 2;

            int totalObjects = Math.addExact(stringPoolCount, heapObjectCount);

            System.out.println("String Pool Objects: " + stringPoolCount);
            System.out.println("Heap Objects: " + heapObjectCount);
            System.out.println("Total Objects: " + totalObjects);
        } catch (IllegalArgumentException | ArithmeticException ex) {
            System.err.println("Input or calculation error: " + ex.getMessage());
        } catch (Exception ex) {
            System.err.println("Unexpected error while running StringMemoryCounter: " + ex.getMessage());
        }
    }
}