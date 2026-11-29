package com.example.backend.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Sous-classe représentant une communauté publique.
 * Hérite de Community avec discriminator "PUBLIC".
 */
@Entity
@DiscriminatorValue("PUBLIC")
@Getter
@Setter
@NoArgsConstructor
public class PublicCommunity extends Community {

    public PublicCommunity(String name, User owner) {
        super(name, owner, false);
    }
}
