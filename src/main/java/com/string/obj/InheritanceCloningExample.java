package com.string.obj;

/**
 * 
 * @author Naveen K Wodeyar
 * @date 10-Dec-2026
 *
 * Parent class representing a person.
 *
 * Parent class does not implement Cloneable.
 */
class PersonClass {

    String personName;

    PersonClass(String personName) {
        this.personName = personName;
    }
}

/**
 * Child class representing a student.
 *
 * Student implements Cloneable.
 */
class Student extends PersonClass implements Cloneable {

    int rollNumber;

    Student(String personName, int rollNumber) {
        super(personName);
        this.rollNumber = rollNumber;
    }

    /**
     * Creates a shallow copy of Student.
     */
    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

/**
 * Demonstrates cloning with inheritance.
 */
public class InheritanceCloningExample {

    public static void main(String[] args)
            throws CloneNotSupportedException {

        Student original = new Student("Rahul", 101);

        // Clone the child object.
        Student cloned = (Student) original.clone();

        System.out.println("Original Name: "
                + original.personName);

        System.out.println("Cloned Name: "
                + cloned.personName);

        System.out.println("Original Roll Number: "
                + original.rollNumber);

        System.out.println("Cloned Roll Number: "
                + cloned.rollNumber);

        System.out.println("Same Object: "
                + (original == cloned));
    }
}
