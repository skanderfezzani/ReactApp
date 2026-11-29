package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Entité User — représente la table "users" dans la base de données.
 *
 * Annotations importantes :
 *
 * @Entity         → Cette classe est liée à une table MySQL
 * @Table          → Nom de la table dans MySQL
 * @Inheritance    → Stratégie d'héritage JPA : SINGLE_TABLE = une seule table pour User + Student + Prof + Admin
 * @DiscriminatorColumn → Colonne qui indique le type de l'utilisateur (STUDENT, PROF, ADMIN)
 *
 * @Getter, @Setter     → Lombok génère automatiquement les getters et setters
 * @NoArgsConstructor   → Lombok génère un constructeur vide (obligatoire pour JPA)
 * @AllArgsConstructor  → Lombok génère un constructeur avec tous les champs
 *
 * UserDetails → Interface Spring Security : permet à Spring de gérer l'authentification
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    /**
     * @Id         → Clé primaire de la table
     * @GeneratedValue → MySQL génère automatiquement l'ID (auto-incrémentation)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom complet de l'utilisateur (ex: "Ahmed Ben Ali")
     * @Column(nullable = false) → Ce champ ne peut pas être vide en base
     */
    @Column(nullable = false)
    private String fullName;

    /**
     * Email — utilisé comme identifiant de connexion
     * unique = true → deux utilisateurs ne peuvent pas avoir le même email
     */
    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Mot de passe — sera toujours stocké encodé avec BCrypt, jamais en clair
     */
    @Column(nullable = false)
    private String password;

    /**
     * Rôle de l'utilisateur : STUDENT, PROF ou ADMIN
     * @Enumerated → JPA stocke le nom du rôle (STRING) et non son numéro d'ordre
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /**
     * Statut du compte : actif (true) ou désactivé (false).
     * L'administrateur peut activer ou désactiver un profil.
     * Un compte désactivé ne peut plus se connecter.
     */
    @Column(nullable = false)
    private boolean enabled = true;

    // ============================================================
    // MÉTHODES de l'interface UserDetails (Spring Security)
    // Spring Security appelle ces méthodes pour vérifier les droits
    // ============================================================

    /**
     * Retourne les rôles/permissions de l'utilisateur.
     * Spring Security utilise ces informations pour l'autorisation.
     * On préfixe avec "ROLE_" selon la convention Spring Security.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + this.role.name()));
    }

    /**
     * Spring Security utilise getUsername() pour identifier l'utilisateur.
     * On retourne l'email car c'est notre identifiant de connexion.
     */
    @Override
    public String getUsername() {
        return this.email;
    }

    /**
     * Les trois méthodes ci-dessous retournent true pour simplifier.
     * En production, tu pourrais gérer des comptes expirés ou désactivés.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
}
