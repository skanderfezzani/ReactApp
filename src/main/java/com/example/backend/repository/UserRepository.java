package com.example.backend.repository;

import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository — interface pour accéder à la base de données.
 *
 * @Repository → Indique à Spring que cette interface gère la persistance
 *
 * JpaRepository<User, Long> → Spring Data JPA génère automatiquement :
 *   - save(user)      → INSERT ou UPDATE
 *   - findById(id)    → SELECT par ID
 *   - findAll()       → SELECT tous les utilisateurs
 *   - delete(user)    → DELETE
 *   - count()         → COUNT(*)
 *   ... et bien d'autres méthodes
 *
 * On ajoute seulement les méthodes spécifiques à nos besoins.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Recherche un utilisateur par son email.
     *
     * Spring Data JPA comprend "findByEmail" et génère automatiquement :
     * SELECT * FROM users WHERE email = ?
     *
     * Optional<User> → le résultat peut être null (Optional évite les NullPointerException)
     */
    Optional<User> findByEmail(String email);

    /**
     * Vérifie si un email existe déjà dans la base.
     *
     * Généré automatiquement :
     * SELECT COUNT(*) > 0 FROM users WHERE email = ?
     *
     * Utile pour éviter les doublons lors de la création d'un compte.
     */
    boolean existsByEmail(String email);
}
