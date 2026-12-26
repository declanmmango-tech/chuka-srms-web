package com.chuka.srmsweb;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, String> {

    Page<Course> findByCourseIdContainingIgnoreCaseOrCourseNameContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
            String courseId, String courseName, String department, Pageable pageable);
}