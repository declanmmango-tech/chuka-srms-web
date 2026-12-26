package com.chuka.srmsweb;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/results")
public class ExaminationResultRestController {

    @Autowired
    private ExaminationResultRepository repo;

    @GetMapping
    public List<ExaminationResult> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ExaminationResult one(@PathVariable String id) {
        return repo.findById(id).orElse(null);
    }

    @PostMapping
    public ExaminationResult add(@RequestBody ExaminationResult r) {
        r.setGrade(ExaminationResultController.calculateGrade(r.getScore()));
        return repo.save(r);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        repo.deleteById(id);
    }
}