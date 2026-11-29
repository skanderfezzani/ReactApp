package com.example.backend.controller;

import com.example.backend.dto.request.CourseDocumentRequest;
import com.example.backend.entity.CourseDocument;
import com.example.backend.service.CourseDocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/documents")
public class CourseDocumentController {

    private final CourseDocumentService documentService;

    public CourseDocumentController(CourseDocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * GET /documents — Consulter les documents pédagogiques.
     * Accessible aux étudiants, professeurs et administrateurs.
     * Supporte un filtre optionnel par module: /documents?module=SOA
     */
    @GetMapping
    public ResponseEntity<List<CourseDocument>> getAllDocuments(@RequestParam(required = false) String module) {
        return ResponseEntity.ok(documentService.getAllDocuments(module));
    }

    /**
     * POST /documents — Déposer un document pédagogique.
     * Réservé aux PROFESSEURS et ADMINISTRATEURS.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('PROF', 'ADMIN')")
    public ResponseEntity<?> uploadDocument(
            @Valid @RequestBody CourseDocumentRequest request,
            Authentication authentication
    ) {
        try {
            String userEmail = authentication.getName();
            CourseDocument doc = documentService.uploadDocument(request, userEmail);
            return ResponseEntity.status(HttpStatus.CREATED).body(doc);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
