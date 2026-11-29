package com.example.backend.dto.request;

import com.example.backend.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * CreateUserRequest — données envoyées par l'ADMIN pour créer un compte.
 *
 * L'admin envoie un JSON comme :
 * {
 *   "fullName": "Ahmed Ben Ali",
 *   "email": "ahmed@iset.tn",
 *   "password": "motdepasse123",
 *   "role": "STUDENT"
 * }
 *
 * Note de sécurité : même si l'admin envoie "ADMIN" comme rôle,
 * le serveur vérifiera et refusera cette valeur dans le service.
 * La sécurité côté serveur est toujours obligatoire.
 */
@Getter
@Setter
public class CreateUserRequest {

    @NotBlank(message = "Le nom complet est obligatoire")
    private String fullName;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;

    @NotNull(message = "Le rôle est obligatoire")
    private Role role; // Accepte uniquement STUDENT ou PROF (vérifié dans le service)
}
