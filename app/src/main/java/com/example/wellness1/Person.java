package com.example.wellness1;

public class Person {
    private String name;
    private String lastName;
    private String gender;
    private String weight;
    private String height;
    private String age;
    private int stepGoal;

    public Person() {
        // Default constructor required for Firebase
    }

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
