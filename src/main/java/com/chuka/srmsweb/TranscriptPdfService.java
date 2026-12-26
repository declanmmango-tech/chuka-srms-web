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
public class TranscriptPdfService {

    @Autowired private StudentRepository studentRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private EnrollmentRepository enrollmentRepo;
    @Autowired private ExaminationResultRepository resultRepo;

    public byte[] generateTranscript(String studentId) throws Exception {
        Student student = studentRepo.findById(studentId).orElse(null);
        if (student == null) throw new IllegalArgumentException("Student not found: " + studentId);

        List<Enrollment> enrollments = enrollmentRepo.findByStudentId(studentId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, out);

        doc.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("Chuka University - Student Transcript", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);
        doc.add(Chunk.NEWLINE);

        Font normalFont = new Font(Font.HELVETICA, 12);
        Font labelFont = new Font(Font.HELVETICA, 12, Font.BOLD);

        doc.add(new Paragraph("Student ID: " + student.getStudentId(), normalFont));
        doc.add(new Paragraph("Name: " + student.getFirstName() + " " + student.getLastName(), normalFont));
        doc.add(new Paragraph("Major: " + (student.getMajor() != null ? student.getMajor() : "-"), normalFont));
        doc.add(new Paragraph("Year / Semester: " + student.getCurrentYear() + " / " + student.getCurrentSemester(), normalFont));
        doc.add(new Paragraph("Academic Status: " + (student.getAcademicStatus() != null ? student.getAcademicStatus() : "-"), normalFont));
        doc.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.2f, 1.2f, 1.5f, 3f, 1f, 1f});

        String[] headers = {"Year", "Sem", "Course ID", "Course Name", "Score", "Grade"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, labelFont));
            cell.setBackgroundColor(new Color(0, 123, 255));
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (Enrollment e : enrollments) {
            Course c = courseRepo.findById(e.getCourseId()).orElse(null);
            ExaminationResult r = resultRepo.findByEnrollmentId(e.getEnrollmentId()).orElse(null);

            table.addCell(String.valueOf(e.getYear()));
            table.addCell(String.valueOf(e.getSemester()));
            table.addCell(e.getCourseId());
            table.addCell(c != null ? c.getCourseName() : "?");
            table.addCell(r != null ? String.valueOf(r.getScore()) : "-");
            table.addCell(r != null ? r.getGrade() : "-");
        }

        doc.add(table);
        doc.add(Chunk.NEWLINE);

        Paragraph footer = new Paragraph("Generated on: " + java.time.LocalDate.now(), normalFont);
        footer.setAlignment(Element.ALIGN_RIGHT);
        doc.add(footer);

        doc.close();
        return out.toByteArray();
    }
}