package com.shalash.escore.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.shalash.escore.domain.AvatarIcon} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AvatarIconDTO implements Serializable {

    private Long id;

    @NotNull
    private String name;

    @NotNull
    private String icon;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AvatarIconDTO)) {
            return false;
        }

        AvatarIconDTO avatarIconDTO = (AvatarIconDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, avatarIconDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AvatarIconDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", icon='" + getIcon() + "'" +
            "}";
    }
}
