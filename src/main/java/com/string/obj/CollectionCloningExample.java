package com.string.obj;


import java.util.ArrayList;
import java.util.List;

/**
 * @author Naveen K Wodeyar
 * @date 09-Dec-2026
 */
class TeamMember implements Cloneable {

    int employeeId;
    List<String> skills;

    TeamMember(int employeeId, List<String> skills) {
        this.employeeId = employeeId;
        this.skills = skills;
    }

    /**
     * Performs shallow cloning.
     */
    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

/**
 * Demonstrates ArrayList behavior during cloning.
 */
public class CollectionCloningExample {

    public static void main(String[] args)
            throws CloneNotSupportedException {

        List<String> skills = new ArrayList<>();

        skills.add("Java");
        skills.add("SQL");

        TeamMember original = new TeamMember(101, skills);

        // Create shallow clone.
        TeamMember cloned = (TeamMember) original.clone();

        // Modify collection through cloned object.
        cloned.skills.add("Spring Boot");

        System.out.println("Original Skills: "
                + original.skills);

        System.out.println("Cloned Skills: "
                + cloned.skills);

        System.out.println("Same List Object: "
                + (original.skills == cloned.skills));
    }
}
