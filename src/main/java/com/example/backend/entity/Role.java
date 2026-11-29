package com.example.backend.entity;

/**
 * Enum représentant les rôles possibles dans l'application.
 *
 * Un enum en Java est une liste fixe de valeurs constantes.
 * Ici, les trois rôles possibles sont : STUDENT, PROF, ADMIN.
 *
 * Spring Security utilisera ces rôles pour contrôler les accès.
 */
public enum Role {
    STUDENT,
    PROF,
    ADMIN
}
