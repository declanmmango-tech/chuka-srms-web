package com.chuka.srmsweb;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class ReportPdfService {

    @Autowired private CourseRepository courseRepo;
    @Autowired private EnrollmentRepository enrollmentRepo;
    @Autowired private TutorRepository tutorRepo;
    @Autowired private CourseAllocationRepository allocationRepo;

    public byte[] courseEnrollmentReport(String courseId) throws Exception {
        Course course = courseRepo.findById(courseId).orElse(null);
        if (course == null) throw new IllegalArgumentException("Course not found: " + courseId);

        List<Enrollment> enrollments = enrollmentRepo.findByCourseId(courseId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font normalFont = new Font(Font.HELVETICA, 12);
        Font labelFont = new Font(Font.HELVETICA, 12, Font.BOLD);

        Paragraph title = new Paragraph("Course Enrollment Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);
        doc.add(Chunk.NEWLINE);

        doc.add(new Paragraph("Course: " + course.getCourseId() + " - " + course.getCourseName(), normalFont));
        doc.add(new Paragraph("Department: " + (course.getDepartment() != null ? course.getDepartment() : "-"), normalFont));
        doc.add(new Paragraph("Credits: " + course.getCredits(), normalFont));
        doc.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2f, 2f, 1.2f, 1.2f, 2f});
        String[] headers = {"Enrollment ID", "Student ID", "Semester", "Year", "Date"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, labelFont));
            cell.setBackgroundColor(new Color(0, 123, 255));
            cell.setPadding(6);
            table.addCell(cell);
        }
        for (Enrollment e : enrollments) {
            table.addCell(e.getEnrollmentId());
            table.addCell(e.getStudentId());
            table.addCell(String.valueOf(e.getSemester()));
            table.addCell(String.valueOf(e.getYear()));
            table.addCell(e.getEnrollmentDate() != null ? e.getEnrollmentDate().toString() : "-");
        }
        doc.add(table);

        Paragraph footer = new Paragraph("Generated on: " + java.time.LocalDate.now(), normalFont);
        footer.setAlignment(Element.ALIGN_RIGHT);
        doc.add(Chunk.NEWLINE);
        doc.add(footer);

        doc.close();
        return out.toByteArray();
    }

    public byte[] tutorCourseLoadReport(String tutorId) throws Exception {
        Tutor tutor = tutorRepo.findById(tutorId).orElse(null);
        if (tutor == null) throw new IllegalArgumentException("Tutor not found: " + tutorId);

        List<CourseAllocation> allocations = allocationRepo.findByTutorId(tutorId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font normalFont = new Font(Font.HELVETICA, 12);
        Font labelFont = new Font(Font.HELVETICA, 12, Font.BOLD);

        Paragraph title = new Paragraph("Tutor Course Load Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);
        doc.add(Chunk.NEWLINE);

        doc.add(new Paragraph("Tutor: " + tutor.getTutorId() + " - " + tutor.getFirstName() + " " + tutor.getLastName(), normalFont));
        doc.add(new Paragraph("Department: " + (tutor.getDepartment() != null ? tutor.getDepartment() : "-"), normalFont));
        doc.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2f, 2f, 1.2f, 1.2f});
        String[] headers = {"Allocation ID", "Course ID", "Semester", "Year"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, labelFont));
            cell.setBackgroundColor(new Color(0, 123, 255));
            cell.setPadding(6);
            table.addCell(cell);
        }
        for (CourseAllocation a : allocations) {
            table.addCell(a.getAllocationId());
            table.addCell(a.getCourseId());
            table.addCell(String.valueOf(a.getSemester()));
            table.addCell(String.valueOf(a.getYear()));
        }
        doc.add(table);

        Paragraph footer = new Paragraph("Generated on: " + java.time.LocalDate.now(), normalFont);
        footer.setAlignment(Element.ALIGN_RIGHT);
        doc.add(Chunk.NEWLINE);
        doc.add(footer);

        doc.close();
        return out.toByteArray();
    }
}