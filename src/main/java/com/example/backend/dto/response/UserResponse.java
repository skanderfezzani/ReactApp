package com.example.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * UserResponse — réponse envoyée pour afficher les informations d'un utilisateur.
 *
 * Utilisé pour :
 *   - GET /auth/me (afficher les infos de l'utilisateur connecté)
 *   - Réponse après création d'un compte par l'admin
 *
 * On n'inclut JAMAIS le mot de passe dans cette réponse.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private String role;
    private String userType; // "Student", "Prof", "Admin"
    private boolean enabled; // Statut du compte (actif / inactif)
}
