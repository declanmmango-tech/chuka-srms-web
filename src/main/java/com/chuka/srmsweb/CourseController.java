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
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseRepository repo;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "") String search,
                       Model model) {
        Page<Course> coursePage;

        if (search.isBlank()) {
            coursePage = repo.findAll(PageRequest.of(page, 5, Sort.by("courseId")));
        } else {
            coursePage = repo.findByCourseIdContainingIgnoreCaseOrCourseNameContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
                    search, search, search,
                    PageRequest.of(page, 5, Sort.by("courseId")));
        }

        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("page", coursePage.getNumber());
        model.addAttribute("totalPages", coursePage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("newCourse", new Course());
        return "courses";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute Course course) {
        repo.save(course);
        return "redirect:/courses";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable String id) {
        repo.deleteById(id);
        return "redirect:/courses";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable String id, Model model) {
        Course c = repo.findById(id).orElse(null);
        if (c == null) return "redirect:/courses";
        model.addAttribute("course", c);
        return "course_edit";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute Course course) {
        repo.save(course);
        return "redirect:/courses";
    }
}