package com.example.myapplication;
import java.util.List;
public class Applicant {
    private Long id;
    private String fullName;
    private String specialty;
    private int score;
    private boolean accepted;
    private List<Comment> comments;
    public Long getId() {
        return id;
    }
    public String getFullName() {
        return fullName;
    }
    public String getSpecialty() {
        return specialty;
    }
    public int getScore() {
        return score;
    }
    public boolean isAccepted() {
        return accepted;
    }
    public List<Comment> getComments() {
        return comments;
    }
}