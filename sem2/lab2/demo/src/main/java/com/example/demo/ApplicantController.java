package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/deleteApplicant/{id}")
    public String deleteApplicant(@PathVariable Long id) {
        applicantService.deleteApplicant(id);
        return "redirect:/";
    }

    @PostMapping("/updateApplicant/{id}")
    public String updateStatus(@PathVariable Long id, @RequestParam boolean accepted) {
        applicantService.updateStatus(id, accepted);
        return "redirect:/";
    }

    @PostMapping("/addComment/{id}")
    public String addComment(@PathVariable Long id, @RequestParam String comment) {
        applicantService.addComment(id, comment);
        return "redirect:/";
    }
}