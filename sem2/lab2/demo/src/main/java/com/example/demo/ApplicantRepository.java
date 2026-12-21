package com.example.demo;

import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ApplicantRepository {
    private List<Applicant> applicantList = new ArrayList<>();

    public void addApplicant(Applicant applicant) {
        applicantList.add(applicant);
    }

    public List<Applicant> getAllApplicants() {
        return applicantList;
    }

    public void deleteApplicant(Long id) {
        applicantList.removeIf(applicant -> applicant.getId().equals(id));
    }

    public Applicant findById(Long id) {
        for (Applicant applicant : applicantList) {
            if (applicant.getId().equals(id)) {
                return applicant;
            }
        }
        return null;
    }
}