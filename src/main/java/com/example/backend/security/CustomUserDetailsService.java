package com.example.backend.security;

import com.example.backend.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * CustomUserDetailsService — charge un utilisateur depuis la base de données.
 *
 * Spring Security appelle ce service quand il a besoin de retrouver un utilisateur
 * à partir de son identifiant (ici, l'email).
 *
 * @Service → Spring gère cette classe comme un service (bean singleton)
 *
 * UserDetailsService → Interface Spring Security avec une seule méthode : loadUserByUsername()
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Injection de dépendances par constructeur (bonne pratique Spring).
     * Spring injecte automatiquement le UserRepository.
     */
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Charge un utilisateur par son email (qu'on appelle "username" par convention Spring).
     *
     * Spring Security appelle cette méthode lors de l'authentification.
     * Si l'email n'existe pas en base, on lance UsernameNotFoundException.
     *
     * @param email → l'email de l'utilisateur (le "username" dans notre contexte)
     * @return UserDetails → notre entité User implémente déjà UserDetails
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur non trouvé avec l'email : " + email
                ));
    }
}
