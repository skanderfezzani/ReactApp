package com.example.backend.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entité Admin — représente un administrateur.
 *
 * Admin hérite de Prof (qui hérite de User) : hiérarchie complète.
 * Un Admin a donc tous les champs de User, et peut avoir des champs de Prof.
 *
 * @DiscriminatorValue("ADMIN") → Dans la colonne "user_type", les admins auront "ADMIN"
 *
 * L'Admin est le SEUL utilisateur autorisé à créer des comptes Students et Profs.
 * Cette règle est appliquée via Spring Security (pas par héritage Java).
 */
@Entity
@DiscriminatorValue("ADMIN")
@Getter
@Setter
@NoArgsConstructor
public class Admin extends Prof {

    /**
     * Champs spécifiques à l'administrateur.
     * Pour l'instant vide.
     */

    /**
     * Constructeur pratique pour créer un administrateur.
     */
    public Admin(String fullName, String email, String password) {
        super();
        this.setFullName(fullName);
        this.setEmail(email);
        this.setPassword(password);
        this.setRole(Role.ADMIN); // Un Admin a toujours le rôle ADMIN
    }
}
