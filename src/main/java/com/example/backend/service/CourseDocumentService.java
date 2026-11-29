package com.example.backend.service;

import com.example.backend.dto.request.CourseDocumentRequest;
import com.example.backend.entity.CourseDocument;
import com.example.backend.entity.Role;
import com.example.backend.entity.User;
import com.example.backend.repository.CourseDocumentRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseDocumentService {

    private final CourseDocumentRepository documentRepository;
    private final UserRepository userRepository;

    public CourseDocumentService(CourseDocumentRepository documentRepository, UserRepository userRepository) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
    }

    /**
     * Liste tous les documents pédagogiques ou filtre par module
     */
    public List<CourseDocument> getAllDocuments(String moduleFilter) {
        if (moduleFilter != null && !moduleFilter.trim().isEmpty()) {
            return documentRepository.findByModuleNameContainingIgnoreCaseOrderByUploadedAtDesc(moduleFilter.trim());
        }
        return documentRepository.findAllByOrderByUploadedAtDesc();
    }

    /**
     * Ajoute un nouveau document pédagogique.
     * Réservé aux professeurs et administrateurs.
     */
    @Transactional
    public CourseDocument uploadDocument(CourseDocumentRequest request, String userEmail) {
        User uploader = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userEmail));

        // Vérification de sécurité : seuls PROF ou ADMIN peuvent partager des documents
        if (uploader.getRole() == Role.STUDENT) {
            throw new RuntimeException("Action refusée : seuls les professeurs peuvent déposer des documents pédagogiques.");
        }

        CourseDocument doc = new CourseDocument();
        doc.setTitle(request.getTitle());
        doc.setDescription(request.getDescription());
        doc.setModuleName(request.getModuleName());
        doc.setFileUrl(request.getFileUrl());
        doc.setUploadedBy(uploader);

        return documentRepository.save(doc);
    }
}
