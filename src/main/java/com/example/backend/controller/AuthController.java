package com.example.backend.controller;

import com.example.backend.dto.request.ChangePasswordRequest;
import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.response.AuthResponse;
import com.example.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController — contrôleur REST pour l'authentification.
 *
 * Ce contrôleur gère les endpoints publics liés à l'authentification.
 *
 * @RestController → Combinaison de @Controller + @ResponseBody
 *                   Toutes les méthodes retournent du JSON automatiquement
 * @RequestMapping → Préfixe commun pour tous les endpoints de ce contrôleur
 *                   Tous les endpoints commenceront par /auth
 * @CrossOrigin    → Autorise les requêtes depuis le frontend React
 *                   (géré aussi par SecurityConfig, double sécurité)
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /auth/login — Connexion de l'utilisateur.
     *
     * Le frontend envoie :
     * POST http://localhost:8080/auth/login
     * Body: { "email": "admin@iset.tn", "password": "admin123" }
     *
     * Le serveur retourne :
     * { "token": "eyJ...", "id": 1, "fullName": "Admin", "email": "...", "role": "ADMIN" }
     *
     * @Valid → déclenche la validation des contraintes (@NotBlank, @Email) sur LoginRequest
     * @RequestBody → Spring lit le JSON du body et le convertit en LoginRequest
     * ResponseEntity → permet de contrôler le code HTTP de la réponse (200, 401, etc.)
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response); // 200 OK avec le token
        } catch (BadCredentialsException e) {
            // 401 Unauthorized si email ou mot de passe incorrect
            return ResponseEntity.status(401).body("Email ou mot de passe incorrect.");
        } catch (Exception e) {
            // 500 Internal Server Error pour les autres erreurs
            return ResponseEntity.status(500).body("Erreur serveur : " + e.getMessage());
        }
    }

    /**
     * GET /auth/me — Retourne les informations de l'utilisateur connecté.
     *
     * Cet endpoint est protégé par le JWT (via JwtAuthFilter + SecurityConfig).
     * Le frontend envoie :
     * GET http://localhost:8080/auth/me
     * Header: Authorization: Bearer eyJ...
     *
     * Le serveur retourne les infos de l'utilisateur identifié par le token.
     *
     * Authentication → Spring Security injecte automatiquement l'utilisateur authentifié
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        // Récupérer l'email de l'utilisateur depuis le contexte Spring Security
        // (mis en place par JwtAuthFilter)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        try {
            AuthResponse response = authService.getCurrentUser(email);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(404).body("Utilisateur non trouvé.");
        }
    }

    /**
     * POST /auth/logout — Déconnexion.
     *
     * Avec JWT, la déconnexion est principalement gérée côté frontend
     * (supprimer le token stocké).
     * Côté serveur, on retourne juste un message de confirmation.
     *
     * Note : pour une vraie invalidation de token côté serveur,
     * il faudrait une liste noire (blacklist) en base de données.
     * Pour ce projet, la déconnexion frontend suffit.
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Déconnexion réussie.");
    }

    /**
     * POST /auth/change-password — Permet à tout utilisateur connecté (ADMIN, PROF, STUDENT)
     * de modifier son propre mot de passe.
     */
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        try {
            authService.changePassword(email, request);
            return ResponseEntity.ok("Mot de passe modifié avec succès.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(404).body("Utilisateur non trouvé.");
        }
    }
}
