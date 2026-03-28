package com.placement.model;

public class Student {
    public int id;
    public String name, email, password, skills, branch;
    public int experience;

    public Student(int id, String name, String email, String password,
                   String skills, String branch, int experience) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.skills = skills;
        this.branch = branch;
        this.experience = experience;
    }
}