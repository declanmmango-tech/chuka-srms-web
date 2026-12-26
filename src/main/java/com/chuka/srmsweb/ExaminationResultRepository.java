package com.chuka.srmsweb;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExaminationResultRepository extends JpaRepository<ExaminationResult, String> {
    Optional<ExaminationResult> findByEnrollmentId(String enrollmentId);
}