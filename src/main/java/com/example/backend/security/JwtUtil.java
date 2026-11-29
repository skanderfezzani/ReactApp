package com.example.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JwtUtil — utilitaire pour créer et valider les tokens JWT.
 *
 * JWT (JSON Web Token) = un token sécurisé en 3 parties séparées par des points :
 *   1. Header   : algorithme de signature (ex: HS256)
 *   2. Payload  : données (email, rôle, date d'expiration)
 *   3. Signature: garantit que le token n'a pas été modifié
 *
 * @Component → Spring gère cette classe comme un bean (singleton réutilisable)
 * @Value     → Injecte les valeurs depuis application.properties
 */
@Component
public class JwtUtil {

    /**
     * Clé secrète lue depuis application.properties (jwt.secret)
     * Elle sert à signer et vérifier les tokens.
     */
    @Value("${jwt.secret}")
    private String secret;

    /**
     * Durée de validité du token en millisecondes (depuis application.properties)
     * 86400000 ms = 24 heures
     */
    @Value("${jwt.expiration}")
    private Long expiration;

    // ============================================================
    // GÉNÉRATION DU TOKEN
    // ============================================================

    /**
     * Génère un token JWT pour un utilisateur.
     *
     * @param userDetails → l'utilisateur connecté (Spring Security)
     * @return le token JWT sous forme de String
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // On ajoute le rôle dans le token pour que le frontend puisse l'utiliser
        claims.put("role", userDetails.getAuthorities().iterator().next().getAuthority());
        return createToken(claims, userDetails.getUsername());
    }

    /**
     * Crée le token JWT avec les données et la signature.
     */
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)                                   // Données dans le token
                .subject(subject)                                 // Email de l'utilisateur
                .issuedAt(new Date(System.currentTimeMillis()))   // Date de création
                .expiration(new Date(System.currentTimeMillis() + expiration)) // Date d'expiration
                .signWith(getSigningKey())                        // Signature avec notre clé secrète
                .compact();                                        // Génère la chaîne finale
    }

    // ============================================================
    // VALIDATION DU TOKEN
    // ============================================================

    /**
     * Vérifie si le token est valide pour un utilisateur donné.
     *
     * @param token       → le JWT reçu depuis le frontend
     * @param userDetails → l'utilisateur trouvé en base de données
     * @return true si le token est valide, false sinon
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    // ============================================================
    // EXTRACTION DES DONNÉES DU TOKEN
    // ============================================================

    /**
     * Extrait l'email (username) du token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extrait la date d'expiration du token.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Méthode générique pour extraire n'importe quelle information du token.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Décode le token et retourne toutes ses données.
     * Lance une exception si le token est invalide ou expiré.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())  // Vérifie la signature avec notre clé
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Vérifie si le token a expiré.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Convertit la clé secrète (String) en objet SecretKey pour JJWT.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
