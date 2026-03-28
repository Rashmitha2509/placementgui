package com.placement.model;

public class Job {
    public int id;
    public String title, company, skills;

    public Job(int id, String title, String company, String skills) {
        this.id = id;
        this.title = title;
        this.company = company;
        this.skills = skills;
    }
}