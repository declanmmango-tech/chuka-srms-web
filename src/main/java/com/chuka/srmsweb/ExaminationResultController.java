package com.chuka.srmsweb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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

    @Autowired private ExaminationResultRepository repo;
    @Autowired private EnrollmentRepository enrollmentRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private MailService mailService;

    @Value("${mail.notifications:false}")
    private boolean notificationsEnabled;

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

        if (notificationsEnabled) {
            try {
                Enrollment e = enrollmentRepo.findById(result.getEnrollmentId()).orElse(null);
                if (e != null) {
                    Student s = studentRepo.findById(e.getStudentId()).orElse(null);
                    if (s != null && s.getEmail() != null && !s.getEmail().isBlank()) {
                        Course c = courseRepo.findById(e.getCourseId()).orElse(null);
                        String courseName = c != null ? c.getCourseName() : e.getCourseId();
                        String subject = "Result ready: " + courseName;
                        String body = "Dear " + s.getFirstName() + ",\n\n"
                                + "Your examination result for " + courseName + " is now available.\n"
                                + "Score: " + result.getScore() + " — Grade: " + result.getGrade() + "\n\n"
                                + "Regards,\nChuka University SRMS";
                        mailService.sendSimple(s.getEmail(), subject, body);
                        System.out.println("Email sent to " + s.getEmail());
                    }
                }
            } catch (Exception ex) {
                System.err.println("Notification error: " + ex.getMessage());
            }
        }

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