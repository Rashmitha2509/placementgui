package com.placement.data;

import java.util.*;
import com.placement.model.*;

public class DataStore {

    public static List<Student> students = new ArrayList<>();
    public static List<Job> jobs = new ArrayList<>();
    public static List<Application> applications = new ArrayList<>();

    static {
        jobs.add(new Job(1, "Java Developer", "Infosys", "Java, SQL"));
        jobs.add(new Job(2, "Web Developer", "TCS", "HTML, CSS, JavaScript"));
        jobs.add(new Job(3, "Python Developer", "Wipro", "Python, Django"));
    }
}