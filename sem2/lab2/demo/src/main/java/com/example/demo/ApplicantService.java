package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ApplicantService {
    private final ApplicantRepository applicantRepository;

    @Autowired
    public ApplicantService(ApplicantRepository applicantRepository) {
        this.applicantRepository = applicantRepository;
    }

    public void addApplicant(Applicant applicant) {
        applicantRepository.addApplicant(applicant);
    }

    public List<Applicant> getAllApplicants() {
        return applicantRepository.getAllApplicants();
    }

    public void deleteApplicant(Long id) {
        applicantRepository.deleteApplicant(id);
    }

    public void updateStatus(Long id, boolean accepted) {
        Applicant applicant = applicantRepository.findById(id);
        if (applicant != null) {
            applicant.setAccepted(accepted);
        }
    }

    public void addComment(Long id, String comment) {
        Applicant applicant = applicantRepository.findById(id);
        if (applicant != null && !comment.trim().isEmpty()) {
            applicant.addComment(comment);
        }
    }
}