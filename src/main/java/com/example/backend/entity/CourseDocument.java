package com.example.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entité CourseDocument — représente une ressource pédagogique (cours, TD, TP).
 *
 * Déposée par les professeurs et consultable par tous les étudiants.
 */
@Entity
@Table(name = "course_documents")
@Getter
@Setter
@NoArgsConstructor
public class CourseDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String moduleName; // Ex: "Architecture SOA", "Java Spring Boot", "Réseaux"

    @Column(nullable = false)
    private String fileUrl; // Lien vers le document (Drive, PDF local, ou URL web)

    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    /**
     * Le professeur (ou admin) qui a mis en ligne le document
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "uploaded_by_id", nullable = false)
    @JsonIgnoreProperties({"password", "authorities", "accountNonExpired", "accountNonLocked", "credentialsNonExpired", "enabled"})
    private User uploadedBy;

    @PrePersist
    public void onPrePersist() {
        if (this.uploadedAt == null) {
            this.uploadedAt = LocalDateTime.now();
        }
    }
}
