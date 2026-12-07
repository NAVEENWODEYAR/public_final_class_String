/**
 * @author Naveen K Wodeyar
 * @date 08-Dec-2026
 */
package com.string.serialize;

/**
 * Demonstrates parseInt() vs valueOf().
 */
public class ParsingDifference {

    public static void main(String[] args) {

        String str = "100";

        // Returns primitive int
        int a = Integer.parseInt(str);

        // Returns Integer wrapper object
        Integer b = Integer.valueOf(str);

        System.out.println(a);
        System.out.println(b);

        // Integer object is automatically unboxed
        System.out.println(a == b);
    }
}