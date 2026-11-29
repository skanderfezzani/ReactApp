package com.example.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * LoginRequest — données envoyées par le frontend lors de la connexion.
 *
 * Le frontend envoie un JSON comme :
 * {
 *   "email": "admin@iset.tn",
 *   "password": "monmotdepasse"
 * }
 *
 * @NotBlank → Le champ ne peut pas être vide ou null
 * @Email    → Le champ doit être un email valide
 *
 * DTO = Data Transfer Object
 * C'est un objet "bête" qui transporte juste des données, sans logique métier.
 * On l'utilise pour ne pas exposer directement nos entités JPA.
 */
@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;
}
