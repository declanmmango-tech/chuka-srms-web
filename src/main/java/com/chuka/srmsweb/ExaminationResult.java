package com.chuka.srmsweb;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "examination_results")
public class ExaminationResult {

    @Id
    @Column(name = "result_id", length = 50)
    private String resultId;

    @Column(name = "enrollment_id", nullable = false, length = 50)
    private String enrollmentId;

    @Column(nullable = false)
    private Integer score;

    @Column(nullable = false, length = 5)
    private String grade;

    @Column(nullable = false)
    private Integer semester;

    @Column(nullable = false)
    private Integer year;

    public String getResultId() { return resultId; }
    public void setResultId(String resultId) { this.resultId = resultId; }

    public String getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(String enrollmentId) { this.enrollmentId = enrollmentId; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
}