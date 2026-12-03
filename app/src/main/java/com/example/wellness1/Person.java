package com.example.wellness1;

public class Person {
    private final String name;
    private final String lastName;
    private final String gender;
    private final String weight;
    private final String height;
    private final String age;
    private final int stepGoal;

    public Person(String name, String lastName, String gender, String weight, String height, String age, int stepGoal) {
        this.name = name;
        this.lastName = lastName;
        this.gender = gender;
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

    public String getGender() {
        return gender;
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
