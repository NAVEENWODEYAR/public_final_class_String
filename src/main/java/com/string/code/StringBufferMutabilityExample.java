package com.string.code;

/**
 * Demonstrates string mutability using the StringBuffer class.
 *
 * StringBuffer is mutable, which means its contents can be modified
 * without creating a new object for every modification.
 *
 * StringBuffer is also synchronized, making it thread-safe.
 *
 * @author Naveen K Wodeyar
 * @date 29-Nov-2026
 *
 */
public class StringBufferMutabilityExample {

    /**
     * Main method - execution starts here.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        // Creating a mutable StringBuffer object
        StringBuffer message = new StringBuffer("Hello");

        System.out.println("Original String: " + message);

        // Appending text to the existing object
        message.append(" World");
        System.out.println("After append: " + message);

        // Inserting text at the specified index
        message.insert(5, " Java");
        System.out.println("After insert: " + message);

        // Replacing characters from index 0 to 5
        message.replace(0, 5, "Hi");
        System.out.println("After replace: " + message);

        // Deleting characters from index 2 to 7
        message.delete(2, 7);
        System.out.println("After delete: " + message);

        // Reversing the existing string
        message.reverse();
        System.out.println("After reverse: " + message);
        
        message.reverse();
        System.out.println("After reverse: " + message);
        
    }
    
}
