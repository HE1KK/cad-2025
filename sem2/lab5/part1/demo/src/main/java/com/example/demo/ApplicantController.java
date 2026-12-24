package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@Controller
public class ApplicantController {
    private final ApplicantService applicantService;

    @Autowired
    public ApplicantController(ApplicantService applicantService) {
        this.applicantService = applicantService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("applicants", applicantService.getAllApplicants());
        return "index";
    }

    @PostMapping("/addApplicant")
    public String addApplicant(@ModelAttribute Applicant applicant) {
        applicantService.addApplicant(applicant);
        return "redirect:/";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping("/deleteApplicant/{id}")
    public String deleteApplicant(@PathVariable Long id) {
        applicantService.deleteApplicant(id);
        return "redirect:/";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/updateApplicant/{id}")
    public String updateStatus(@PathVariable Long id, @RequestParam boolean accepted) {
        applicantService.updateStatus(id, accepted);
        return "redirect:/";
    }

    @PreAuthorize("hasAnyRole('MODERATOR', 'SECRETARY')")
    @PostMapping("/addComment/{id}")
    public String addComment(@PathVariable Long id, @RequestParam String comment) {
        applicantService.addComment(id, comment);
        return "redirect:/";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/logout")
    public String logoutPage() {
        return "logout";
    }

    @GetMapping("/api")
    @PreAuthorize("hasAnyRole('USER', 'SECRETARY', 'MODERATOR')")
    public ResponseEntity<List<Applicant>> getAllApplicantsApi() {
        List<Applicant> applicants = applicantService.getAllApplicants();
        return ResponseEntity.ok(applicants);
    }

    @DeleteMapping("/api/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<Void> deleteApplicantApi(@PathVariable Long id) {
        applicantService.deleteApplicant(id);
        return ResponseEntity.ok().build();
    }
}