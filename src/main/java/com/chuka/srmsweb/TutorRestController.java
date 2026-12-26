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
@RequestMapping("/api/tutors")
public class TutorRestController {

    @Autowired
    private TutorRepository repo;

    @GetMapping
    public List<Tutor> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Tutor one(@PathVariable String id) {
        return repo.findById(id).orElse(null);
    }

    @PostMapping
    public Tutor add(@RequestBody Tutor t) {
        return repo.save(t);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        repo.deleteById(id);
    }
}