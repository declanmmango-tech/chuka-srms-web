package com.chuka.srmsweb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentRepository repo;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "") String search,
                       Model model) {
        Page<Student> studentPage;

        if (search.isBlank()) {
            studentPage = repo.findAll(PageRequest.of(page, 5, Sort.by("studentId")));
        } else {
            studentPage = repo.findByStudentIdContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                    search, search, search,
                    PageRequest.of(page, 5, Sort.by("studentId")));
        }

        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("page", studentPage.getNumber());
        model.addAttribute("totalPages", studentPage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("newStudent", new Student());
        return "students";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute Student student) {
        repo.save(student);
        return "redirect:/students";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable String id) {
        repo.deleteById(id);
        return "redirect:/students";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable String id, Model model) {
        Student s = repo.findById(id).orElse(null);
        if (s == null) return "redirect:/students";
        model.addAttribute("student", s);
        return "student_edit";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute Student student) {
        repo.save(student);
        return "redirect:/students";
    }
}