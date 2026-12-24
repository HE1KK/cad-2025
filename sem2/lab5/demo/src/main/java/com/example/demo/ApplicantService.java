package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ApplicantService {
    private final ApplicantRepository applicantRepository;
    private final CommentRepository commentRepository;

    @Autowired
    public ApplicantService(ApplicantRepository applicantRepository, CommentRepository commentRepository) {
        this.applicantRepository = applicantRepository;
        this.commentRepository = commentRepository;
    }

    public void addApplicant(Applicant applicant) {
        applicantRepository.save(applicant);
    }

    public List<Applicant> getAllApplicants() {
        return applicantRepository.findAll();
    }

    public void deleteApplicant(Long id) {
        applicantRepository.deleteById(id);
    }

    public void updateStatus(Long id, boolean accepted) {
        Applicant applicant = applicantRepository.findById(id).orElse(null);
        if (applicant != null) {
            applicant.setAccepted(accepted);
            applicantRepository.save(applicant);
        }
    }

    public void addComment(Long id, String commentText) {
        Applicant applicant = applicantRepository.findById(id).orElse(null);
        if (applicant != null && !commentText.trim().isEmpty()) {
            Comment comment = new Comment(commentText, applicant);
            commentRepository.save(comment);
        }
    }
}