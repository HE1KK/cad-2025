package com.example.demo;

import java.util.ArrayList;
import java.util.List;

public class Applicant {
    private static Long nextId = 1L;
    private Long id;
    private String fullName;
    private String specialty;
    private int score;
    private boolean accepted;
    private List<String> comments = new ArrayList<>();

    public Applicant() {
        this.id = generateId();
    }

    public Applicant(String fullName, String specialty, int score) {
        this.id = generateId();
        this.fullName = fullName;
        this.specialty = specialty;
        this.score = score;
        this.accepted = false;
    }

    private synchronized Long generateId() {
        return nextId++;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }

    public List<String> getComments() {
        return comments;
    }

    public void addComment(String comment) {
        this.comments.add(comment);
    }
}