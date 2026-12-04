package com.example.backend.service;

import com.example.backend.dto.request.ChangePasswordRequest;
import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.response.AuthResponse;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * AuthService — logique métier de l'authentification.
 *
 * Ce service gère :
 *   - La vérification des identifiants (email + mot de passe)
 *   - La génération du token JWT
 *   - La récupération des infos de l'utilisateur connecté
 *
 * @Service → Spring gère ce service comme un bean singleton
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Authentifie un utilisateur et génère un token JWT.
     *
     * Étapes :
     *   1. Spring Security vérifie email + mot de passe via AuthenticationManager
     *      → appelle CustomUserDetailsService.loadUserByUsername(email)
     *      → compare le mot de passe avec BCrypt
     *   2. Si les identifiants sont corrects, on génère un JWT
     *   3. On retourne le token + les infos de l'utilisateur
     *
     * @param request → email et mot de passe du formulaire de connexion
     * @return AuthResponse → token JWT + infos utilisateur
     * @throws BadCredentialsException si email ou mot de passe incorrect
     */
    public AuthResponse login(LoginRequest request) {
        // 1. Vérifier les identifiants avec Spring Security
        // Si incorrects → lance automatiquement BadCredentialsException
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. Récupérer l'utilisateur authentifié
        User user = (User) authentication.getPrincipal();

        // 3. Générer le token JWT
        String token = jwtUtil.generateToken(user);

        // 4. Retourner le token et les informations de l'utilisateur
        return new AuthResponse(
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    /**
     * Retourne les informations de l'utilisateur actuellement connecté.
     *
     * @param email → extrait du token JWT par le contrôleur
     * @return AuthResponse → infos de l'utilisateur (sans nouveau token)
     */
    public AuthResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + email));

        return new AuthResponse(
                null,  // Pas de nouveau token ici
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    /**
     * Modifie le mot de passe de l'utilisateur connecté (tous rôles).
     */
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + email));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Mot de passe actuel incorrect.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
