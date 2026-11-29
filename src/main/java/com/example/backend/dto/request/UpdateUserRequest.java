package com.example.backend.dto.request;

import com.example.backend.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * UpdateUserRequest — données envoyées par l'administrateur pour modifier un compte utilisateur.
 */
@Getter
@Setter
public class UpdateUserRequest {

    @NotBlank(message = "Le nom complet est obligatoire")
    private String fullName;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    private String email;

    // Mot de passe optionnel lors d'une mise à jour (s'il est vide, on conserve l'ancien)
    private String password;

    @NotNull(message = "Le rôle est obligatoire")
    private Role role;
}
