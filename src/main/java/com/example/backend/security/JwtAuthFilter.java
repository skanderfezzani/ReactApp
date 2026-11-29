package com.example.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JwtAuthFilter — filtre qui intercepte chaque requête HTTP pour vérifier le JWT.
 *
 * Ce filtre s'exécute UNE FOIS par requête (OncePerRequestFilter).
 * Son rôle : vérifier si le token JWT dans l'en-tête Authorization est valide,
 * et si oui, authentifier l'utilisateur dans le contexte Spring Security.
 *
 * Flux d'une requête :
 *   1. Frontend envoie : GET /auth/me avec header "Authorization: Bearer eyJ..."
 *   2. Ce filtre intercepte la requête
 *   3. Extrait et vérifie le token
 *   4. Si valide, authentifie l'utilisateur
 *   5. Passe la requête au contrôleur
 *
 * @Component → Spring gère ce filtre automatiquement
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Lire l'en-tête Authorization
        final String authHeader = request.getHeader("Authorization");

        // 2. Si l'en-tête est absent ou ne commence pas par "Bearer ", on passe au suivant
        //    (la requête sera refusée plus loin par Spring Security si l'endpoint est protégé)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extraire le token (supprimer le préfixe "Bearer ")
        // "Bearer eyJhbGci..." → "eyJhbGci..."
        final String jwt = authHeader.substring(7);

        try {
            // 4. Extraire l'email depuis le token
            final String userEmail = jwtUtil.extractUsername(jwt);

            // 5. Si on a un email ET que l'utilisateur n'est pas déjà authentifié
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. Charger l'utilisateur depuis la base de données
                UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

                // 7. Valider le token
                if (jwtUtil.validateToken(jwt, userDetails)) {

                    // 8. Créer un objet d'authentification Spring Security
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,                        // Pas besoin du mot de passe ici
                                    userDetails.getAuthorities() // Rôles de l'utilisateur
                            );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 9. Enregistrer l'authentification dans le contexte Spring Security
                    // À partir de ce moment, Spring sait qui fait la requête
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Token invalide ou expiré → on ne fait rien, Spring Security refusera l'accès
            logger.warn("JWT invalide ou expiré : " + e.getMessage());
        }

        // 10. Passer la requête au filtre ou contrôleur suivant
        filterChain.doFilter(request, response);
    }
}
