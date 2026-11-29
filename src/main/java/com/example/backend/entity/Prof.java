package com.example.backend.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entité Prof — représente un professeur.
 *
 * Prof hérite de User : il a donc id, fullName, email, password, role.
 *
 * @DiscriminatorValue("PROF") → Dans la colonne "user_type", les profs auront "PROF"
 *
 * Note : Admin hérite de Prof (selon le diagramme de classes).
 * Cela signifie qu'un Admin "est" aussi un Prof dans la hiérarchie.
 */
@Entity
@DiscriminatorValue("PROF")
@Getter
@Setter
@NoArgsConstructor
public class Prof extends User {

    /**
     * Champs spécifiques au professeur.
     * Pour l'instant vide — on peut ajouter plus tard : spécialité, département, etc.
     */

    /**
     * Constructeur pratique pour créer un professeur.
     */
    public Prof(String fullName, String email, String password) {
        super();
        this.setFullName(fullName);
        this.setEmail(email);
        this.setPassword(password);
        this.setRole(Role.PROF); // Un Prof a toujours le rôle PROF
    }
}
