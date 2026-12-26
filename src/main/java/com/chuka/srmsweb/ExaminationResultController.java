package com.chuka.srmsweb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/results")
public class ExaminationResultController {

    @Autowired
    private ExaminationResultRepository repo;

    @Autowired
    private EnrollmentRepository enrollmentRepo;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("results", repo.findAll());
        model.addAttribute("newResult", new ExaminationResult());
        model.addAttribute("enrollments", enrollmentRepo.findAll());
        return "results";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute ExaminationResult result) {
        result.setGrade(calculateGrade(result.getScore()));
        repo.save(result);
        return "redirect:/results";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable String id) {
        repo.deleteById(id);
        return "redirect:/results";
    }

    public static String calculateGrade(Integer score) {
        if (score == null) return "F";
        if (score >= 70) return "A";
        if (score >= 60) return "B";
        if (score >= 50) return "C";
        if (score >= 40) return "D";
        return "F";
    }
}