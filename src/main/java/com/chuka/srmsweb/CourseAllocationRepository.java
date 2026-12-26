package com.chuka.srmsweb;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseAllocationRepository extends JpaRepository<CourseAllocation, String> {
    List<CourseAllocation> findByTutorId(String tutorId);
}