package com.example.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * SecurityConfig — configuration principale de Spring Security.
 *
 * Cette classe définit :
 *   - Quels endpoints sont publics (accessibles sans token)
 *   - Quels endpoints sont protégés (nécessitent un token valide)
 *   - Quels endpoints sont réservés à certains rôles
 *   - L'encodeur de mot de passe (BCrypt)
 *   - La politique de session (STATELESS avec JWT)
 *   - La configuration CORS (pour autoriser le frontend React)
 *
 * @Configuration    → Cette classe contient des beans Spring
 * @EnableWebSecurity → Active Spring Security
 * @EnableMethodSecurity → Permet d'utiliser @PreAuthorize sur les méthodes
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(CustomUserDetailsService userDetailsService, JwtAuthFilter jwtAuthFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthFilter = jwtAuthFilter;
    }

    /**
     * Définit les règles de sécurité pour toutes les requêtes HTTP.
     *
     * SecurityFilterChain → chaîne de filtres appliqués à chaque requête
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Désactiver CSRF : inutile avec JWT (CSRF protège les sessions cookies)
                .csrf(csrf -> csrf.disable())

                // Configurer CORS pour autoriser les requêtes depuis React (port 5173)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Définir les règles d'accès par endpoint
                .authorizeHttpRequests(auth -> auth
                        // Endpoints publics (pas besoin de token)
                        .requestMatchers("/auth/login").permitAll()
                        .requestMatchers("/auth/logout").permitAll()

                        // Endpoints réservés à l'ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Tous les autres endpoints nécessitent une authentification
                        .anyRequest().authenticated()
                )

                // Politique de session : STATELESS = pas de session serveur
                // Chaque requête doit contenir un JWT valide
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Utiliser notre provider d'authentification personnalisé
                .authenticationProvider(authenticationProvider())

                // Ajouter notre filtre JWT AVANT le filtre d'authentification par défaut
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configuration CORS — autorise le frontend React à communiquer avec le backend.
     *
     * CORS = Cross-Origin Resource Sharing
     * Sans cette configuration, le navigateur bloquerait les requêtes
     * de http://localhost:5173 (React) vers http://localhost:8080 (Spring Boot).
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Autoriser uniquement le frontend React en développement
        configuration.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000"));

        // Méthodes HTTP autorisées
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // En-têtes autorisés (incluant Authorization pour le JWT)
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept"));

        // Autoriser l'envoi de cookies (pour une future gestion des refresh tokens)
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Appliquer à tous les endpoints
        return source;
    }

    /**
     * BCryptPasswordEncoder — encode les mots de passe avec BCrypt.
     *
     * BCrypt est un algorithme de hachage sécurisé :
     *   - Irréversible : impossible de retrouver le mot de passe depuis son hash
     *   - Chaque hash est unique (salt aléatoire intégré)
     *   - Coûteux à calculer : résiste aux attaques par force brute
     *
     * @Bean → Spring crée ce bean et l'injecte partout où PasswordEncoder est demandé
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationProvider — composant qui vérifie les identifiants.
     *
     * DaoAuthenticationProvider :
     *   1. Charge l'utilisateur depuis la BDD via CustomUserDetailsService
     *   2. Compare le mot de passe envoyé avec le hash en base (via BCrypt)
     *   3. Retourne l'authentification si c'est correct
     *
     * Note : Spring Boot 4.x requiert de passer le UserDetailsService
     * directement dans le constructeur (API modifiée vs Spring Boot 3.x).
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * AuthenticationManager — gestionnaire principal d'authentification.
     * Utilisé dans le AuthController pour déclencher la vérification des identifiants.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
