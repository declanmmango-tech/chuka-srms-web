package com.chuka.srmsweb;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "course_allocations")
public class CourseAllocation {

    @Id
    @Column(name = "allocation_id", length = 50)
    private String allocationId;

    @Column(name = "course_id", nullable = false, length = 50)
    private String courseId;

    @Column(name = "tutor_id", nullable = false, length = 50)
    private String tutorId;

    @Column(nullable = false)
    private Integer semester;

    @Column(nullable = false)
    private Integer year;

    public String getAllocationId() { return allocationId; }
    public void setAllocationId(String allocationId) { this.allocationId = allocationId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
}