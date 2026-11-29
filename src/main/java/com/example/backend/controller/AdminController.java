package com.example.backend.controller;

import com.example.backend.dto.request.CreateUserRequest;
import com.example.backend.dto.response.UserResponse;
import com.example.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AdminController — contrôleur REST pour les actions réservées à l'Admin.
 *
 * TOUS les endpoints de ce contrôleur (/admin/**) sont protégés par Spring Security.
 * La règle dans SecurityConfig est : .requestMatchers("/admin/**").hasRole("ADMIN")
 * Cela signifie que seul un utilisateur avec le rôle ADMIN peut y accéder.
 *
 * Si un non-admin essaie d'accéder → 403 Forbidden automatiquement.
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    /**
     * POST /admin/users — Créer un nouveau compte (étudiant ou professeur).
     *
     * L'Admin envoie :
     * POST http://localhost:8080/admin/users
     * Header: Authorization: Bearer eyJ... (token de l'Admin)
     * Body: {
     *   "fullName": "Ahmed Ben Ali",
     *   "email": "ahmed@iset.tn",
     *   "password": "motdepasse123",
     *   "role": "STUDENT"
     * }
     *
     * @PreAuthorize → Vérification de rôle au niveau de la méthode (double sécurité)
     * @Valid        → Valide les contraintes du DTO (email valide, champs non vides)
     * @RequestBody  → Lit le JSON du body
     */
    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            
            UserResponse response = userService.createUser(request);
            // 201 Created avec les infos du compte créé
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            // 400 Bad Request si l'email existe déjà ou rôle invalide
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * GET /admin/users — Lister tous les utilisateurs.
     *
     * L'Admin peut voir tous les comptes existants.
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * PUT /admin/users/{id} — Modifier les informations d'un utilisateur existant.
     */
    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody com.example.backend.dto.request.UpdateUserRequest request,
            org.springframework.security.core.Authentication authentication
    ) {
        try {
            String adminEmail = authentication.getName();
            UserResponse response = userService.updateUser(id, request, adminEmail);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * DELETE /admin/users/{id} — Supprimer un compte utilisateur.
     */
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication
    ) {
        try {
            String adminEmail = authentication.getName();
            userService.deleteUser(id, adminEmail);
            return ResponseEntity.ok("Compte utilisateur supprimé avec succès.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * PATCH /admin/users/{id}/status — Activer ou désactiver le statut d'un utilisateur.
     */
    @PatchMapping("/users/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> toggleUserStatus(
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication
    ) {
        try {
            String adminEmail = authentication.getName();
            UserResponse response = userService.toggleUserStatus(id, adminEmail);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
