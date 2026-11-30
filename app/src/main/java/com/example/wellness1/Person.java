package com.example.wellness1;

public class Person {
    private String name;
    private String lastName;
    private String weight;
    private String height;
    private String age;
    private int stepGoal;

    public Person(String name, String lastName, String weight, String height, String age, int stepGoal) {
        this.name = name;
        this.lastName = lastName;
        this.weight = weight;
        this.height = height;
        this.age = age;
        this.stepGoal = stepGoal;
    }

    public String getName() {
        return name;
    }

    public String getLastName() {
        return lastName;
    }

    public String getWeight() {
        return weight;
    }

    public String getHeight() {
        return height;
    }

    public String getAge() {
        return age;
    }

    public int getStepGoal() {
        return stepGoal;
    }
}
