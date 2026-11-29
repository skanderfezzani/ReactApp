package com.example.backend.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entité Student — représente un étudiant.
 *
 * Student hérite de User : il a donc id, fullName, email, password, role.
 *
 * @Entity          → Cette classe est aussi une entité JPA
 * @DiscriminatorValue("STUDENT") → Dans la colonne "user_type" de la table "users",
 *                                   les lignes de type Student auront la valeur "STUDENT"
 *
 * Tu peux ajouter ici des champs spécifiques aux étudiants (ex: matricule, classe...)
 * pour l'instant, on garde simple.
 */
@Entity
@DiscriminatorValue("STUDENT")
@Getter
@Setter
@NoArgsConstructor
public class Student extends User {

    /**
     * Champs spécifiques à l'étudiant.
     * Pour l'instant vide — on peut ajouter plus tard : matricule, classe, etc.
     */

    /**
     * Constructeur pratique pour créer un étudiant facilement.
     * On appelle le constructeur du parent (User) avec super().
     */
    public Student(String fullName, String email, String password) {
        super();
        this.setFullName(fullName);
        this.setEmail(email);
        this.setPassword(password);
        this.setRole(Role.STUDENT); // Un Student a toujours le rôle STUDENT
    }
}
