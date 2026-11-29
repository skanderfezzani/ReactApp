package com.example.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * AuthResponse — réponse envoyée au frontend après une connexion réussie.
 *
 * Le serveur retourne un JSON comme :
 * {
 *   "token": "eyJhbGciOiJIUzI1NiJ9...",
 *   "id": 1,
 *   "fullName": "Admin ISET",
 *   "email": "admin@iset.tn",
 *   "role": "ADMIN"
 * }
 *
 * Le frontend stockera le token et l'utilisera pour les prochaines requêtes.
 * On n'envoie JAMAIS le mot de passe dans la réponse.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;    // Le JWT que le frontend devra envoyer avec chaque requête
    private Long id;
    private String fullName;
    private String email;
    private String role;     // "STUDENT", "PROF" ou "ADMIN"
}
