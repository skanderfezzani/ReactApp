package com.example.backend.repository;

import com.example.backend.entity.CourseDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseDocumentRepository extends JpaRepository<CourseDocument, Long> {
    /**
     * Retourne tous les documents triés du plus récent au plus ancien
     */
    List<CourseDocument> findAllByOrderByUploadedAtDesc();

    /**
     * Recherche par matière/module (ex: "SOA")
     */
    List<CourseDocument> findByModuleNameContainingIgnoreCaseOrderByUploadedAtDesc(String moduleName);
}
