package com.shalash.escore.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.shalash.escore.domain.FavoriteCharacter} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FavoriteCharacterDTO implements Serializable {

    private Long id;

    @NotNull
    private String name;

    private String icon;

    private String gameName;

    private PlayerDTO player;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public PlayerDTO getPlayer() {
        return player;
    }

    public void setPlayer(PlayerDTO player) {
        this.player = player;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FavoriteCharacterDTO)) {
            return false;
        }

        FavoriteCharacterDTO favoriteCharacterDTO = (FavoriteCharacterDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, favoriteCharacterDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "FavoriteCharacterDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", icon='" + getIcon() + "'" +
            ", gameName='" + getGameName() + "'" +
            ", player=" + getPlayer() +
            "}";
    }
}
