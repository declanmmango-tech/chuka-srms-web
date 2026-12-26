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
@RequestMapping("/allocations")
public class CourseAllocationController {

    @Autowired
    private CourseAllocationRepository repo;

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private TutorRepository tutorRepo;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("allocations", repo.findAll());
        model.addAttribute("newAllocation", new CourseAllocation());
        model.addAttribute("courses", courseRepo.findAll());
        model.addAttribute("tutors", tutorRepo.findAll());
        return "allocations";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute CourseAllocation allocation) {
        repo.save(allocation);
        return "redirect:/allocations";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable String id) {
        repo.deleteById(id);
        return "redirect:/allocations";
    }
}