package com.placement.service;

public class MatchingService {

    public static double calculateMatch(String studentSkills, String jobSkills) {

        String[] s = studentSkills.toLowerCase().split(",");
        String[] j = jobSkills.toLowerCase().split(",");

        int match = 0;

        for(String ss : s){
            for(String jj : j){
                if(ss.trim().equals(jj.trim())){
                    match++;
                }
            }
        }

        return (double) match / j.length * 100;
    }
}