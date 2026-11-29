package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Classe "Community" du diagramme (id, name, isPrivate).
 * Deux sous-classes : PublicCommunity et PrivateCommunity (héritage SINGLE_TABLE : table "communities").
 */
@Entity
@Table(name = "communities")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "community_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
public abstract class Community {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    // Attribut "isPrivate" du diagramme (colonne is_private)
    @Column(name = "is_private", nullable = false)
    private boolean privateCommunity;

    // Plusieurs communautés -> un propriétaire (relation User 1..* Community du diagramme)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    // Plusieurs membres <-> plusieurs communautés : table intermédiaire community_members
    @ManyToMany
    @JoinTable(name = "community_members",
               joinColumns = @JoinColumn(name = "community_id"),
               inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<User> members = new HashSet<>();

    protected Community() {}

    protected Community(String name, User owner, boolean privateCommunity) {
        this.name = name;
        this.owner = owner;
        this.privateCommunity = privateCommunity;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public boolean isPrivate() { return privateCommunity; }
    public User getOwner() { return owner; }
    public Set<User> getMembers() { return members; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPrivate(boolean privateCommunity) { this.privateCommunity = privateCommunity; }
    public void setOwner(User owner) { this.owner = owner; }
    public void setMembers(Set<User> members) { this.members = members; }

    // Clé d'accès : null pour une communauté publique, redéfinie dans PrivateCommunity
    public String getAccessKey() { return null; }
}
