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
@RequestMapping("/tutors")
public class TutorController {

    @Autowired
    private TutorRepository repo;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tutors", repo.findAll());
        model.addAttribute("newTutor", new Tutor());
        return "tutors";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute Tutor tutor) {
        repo.save(tutor);
        return "redirect:/tutors";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable String id) {
        repo.deleteById(id);
        return "redirect:/tutors";
    }
}