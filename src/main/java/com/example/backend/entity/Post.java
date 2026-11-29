package com.example.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité Post — représente une publication ou annonce sur le fil d'actualité.
 *
 * Champs :
 * - id : identifiant unique
 * - title : titre de la publication
 * - content : texte du message
 * - category : matière ou catégorie (ex: "Développement Web", "SOA", "Général")
 * - createdAt : date et heure de publication
 * - author : l'utilisateur qui a écrit le post (Professeur, Étudiant ou Admin)
 * - comments : liste des commentaires associés
 */
@Entity
@Table(name = "posts")
@Getter
@Setter
@NoArgsConstructor
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(nullable = false)
    private String category; // ex: "Informatique", "SOA", "Base de données", "Général"

    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * L'auteur du post.
     * Relation ManyToOne : plusieurs posts peuvent être écrits par un même utilisateur.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "author_id", nullable = false)
    @JsonIgnoreProperties({"password", "authorities", "accountNonExpired", "accountNonLocked", "credentialsNonExpired", "enabled"})
    private User author;

    /**
     * Liste des commentaires liés à ce post.
     * CascadeType.ALL : si on supprime le post, les commentaires sont supprimés aussi.
     */
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<Comment> comments = new ArrayList<>();

    @PrePersist
    public void onPrePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
