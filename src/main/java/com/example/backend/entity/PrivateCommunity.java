package com.example.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Sous-classe représentant une communauté privée (avec clé d'accès et limite de membres).
 * Définie dans le diagramme de classes UML : Private (key, nbMax).
 */
@Entity
@DiscriminatorValue("PRIVATE")
@Getter
@Setter
@NoArgsConstructor
public class PrivateCommunity extends Community {

    @Column(name = "access_key", length = 100)
    private String key;

    @Column(name = "nb_max")
    private Integer nbMax;

    public PrivateCommunity(String name, User owner, String key, Integer nbMax) {
        super(name, owner, true);
        this.key = key;
        this.nbMax = nbMax;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Integer getNbMax() {
        return nbMax;
    }

    public void setNbMax(Integer nbMax) {
        this.nbMax = nbMax;
    }

    @Override
    public String getAccessKey() {
        return this.key;
    }
}
