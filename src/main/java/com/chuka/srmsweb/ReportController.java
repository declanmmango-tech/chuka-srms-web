package com.chuka.srmsweb;

import com.chuka.srmsweb.CustomUserDetailsService.SrmsUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/reports")
public class ReportController {

    @Autowired private StudentRepository studentRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private TutorRepository tutorRepo;
    @Autowired private EnrollmentRepository enrollmentRepo;
    @Autowired private ExaminationResultRepository resultRepo;
    @Autowired private CourseAllocationRepository allocationRepo;
    @Autowired private TranscriptPdfService pdfService;
    @Autowired private ReportPdfService reportPdfService;

    private boolean isAdmin(Authentication auth) {
        SrmsUserDetails u = (SrmsUserDetails) auth.getPrincipal();
        return "ADMIN".equalsIgnoreCase(u.getRole());
    }

    @GetMapping
    public String reportsHome(Model model, Authentication auth) {
        SrmsUserDetails u = (SrmsUserDetails) auth.getPrincipal();
        model.addAttribute("role", u.getRole());
        model.addAttribute("linkedStudentId", u.getLinkedStudentId());

        if (isAdmin(auth)) {
            model.addAttribute("students", studentRepo.findAll());
            model.addAttribute("courses", courseRepo.findAll());
            model.addAttribute("tutors", tutorRepo.findAll());
        }
        return "reports";
    }

    @GetMapping("/transcript")
    public String transcript(@RequestParam(required = false) String studentId,
                             Model model, Authentication auth) {
        SrmsUserDetails u = (SrmsUserDetails) auth.getPrincipal();

        String effectiveId = isAdmin(auth) ? studentId : u.getLinkedStudentId();
        if (effectiveId == null || effectiveId.isBlank()) {
            model.addAttribute("student", null);
            model.addAttribute("rows", List.of());
            return "transcript";
        }

        Student student = studentRepo.findById(effectiveId).orElse(null);
        List<Enrollment> enrollments = enrollmentRepo.findByStudentId(effectiveId);

        class Row {
            public String year, semester, courseId, courseName, score, grade;
            Row(String y, String s, String cid, String cname, String sc, String gr) {
                year = y; semester = s; courseId = cid; courseName = cname; score = sc; grade = gr;
            }
        }
        List<Row> rows = new ArrayList<>();
        for (Enrollment e : enrollments) {
            Course c = courseRepo.findById(e.getCourseId()).orElse(null);
            ExaminationResult r = resultRepo.findByEnrollmentId(e.getEnrollmentId()).orElse(null);
            rows.add(new Row(
                    String.valueOf(e.getYear()),
                    String.valueOf(e.getSemester()),
                    e.getCourseId(),
                    c != null ? c.getCourseName() : "?",
                    r != null ? String.valueOf(r.getScore()) : "-",
                    r != null ? r.getGrade() : "-"
            ));
        }

        model.addAttribute("student", student);
        model.addAttribute("rows", rows);
        return "transcript";
    }

    @GetMapping("/transcript/pdf")
    public ResponseEntity<byte[]> transcriptPdf(@RequestParam(required = false) String studentId,
                                                Authentication auth) throws Exception {
        SrmsUserDetails u = (SrmsUserDetails) auth.getPrincipal();
        String effectiveId = isAdmin(auth) ? studentId : u.getLinkedStudentId();
        if (effectiveId == null || effectiveId.isBlank())
            throw new IllegalArgumentException("Student ID is required");

        byte[] pdf = pdfService.generateTranscript(effectiveId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment",
                "transcript_" + effectiveId.replace("/", "_") + ".pdf");
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    @GetMapping("/course")
    public String courseReport(@RequestParam String courseId, Model model, Authentication auth) {
        if (!isAdmin(auth)) return "redirect:/reports/transcript";

        Course course = courseRepo.findById(courseId).orElse(null);
        List<Enrollment> enrollments = enrollmentRepo.findByCourseId(courseId);
        model.addAttribute("course", course);
        model.addAttribute("enrollments", enrollments);
        return "course_report";
    }

    @GetMapping("/course/pdf")
    public ResponseEntity<byte[]> coursePdf(@RequestParam String courseId, Authentication auth) throws Exception {
        if (!isAdmin(auth)) throw new IllegalStateException("Admin only");
        byte[] pdf = reportPdfService.courseEnrollmentReport(courseId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "course_" + courseId + ".pdf");
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    @GetMapping("/tutor")
    public String tutorReport(@RequestParam String tutorId, Model model, Authentication auth) {
        if (!isAdmin(auth)) return "redirect:/reports/transcript";

        Tutor tutor = tutorRepo.findById(tutorId).orElse(null);
        List<CourseAllocation> allocations = allocationRepo.findByTutorId(tutorId);
        model.addAttribute("tutor", tutor);
        model.addAttribute("allocations", allocations);
        return "tutor_report";
    }

    @GetMapping("/tutor/pdf")
    public ResponseEntity<byte[]> tutorPdf(@RequestParam String tutorId, Authentication auth) throws Exception {
        if (!isAdmin(auth)) throw new IllegalStateException("Admin only");
        byte[] pdf = reportPdfService.tutorCourseLoadReport(tutorId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "tutor_" + tutorId + ".pdf");
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}