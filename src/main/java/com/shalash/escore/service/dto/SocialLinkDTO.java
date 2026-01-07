package com.shalash.escore.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.shalash.escore.domain.SocialLink} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SocialLinkDTO implements Serializable {

    private Long id;

    @NotNull
    private String name;

    private String icon;

    @NotNull
    private String url;

    private PlayerDTO player;

    private TeamDTO team;

    private TournamentDTO tournament;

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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public PlayerDTO getPlayer() {
        return player;
    }

    public void setPlayer(PlayerDTO player) {
        this.player = player;
    }

    public TeamDTO getTeam() {
        return team;
    }

    public void setTeam(TeamDTO team) {
        this.team = team;
    }

    public TournamentDTO getTournament() {
        return tournament;
    }

    public void setTournament(TournamentDTO tournament) {
        this.tournament = tournament;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SocialLinkDTO)) {
            return false;
        }

        SocialLinkDTO socialLinkDTO = (SocialLinkDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, socialLinkDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SocialLinkDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", icon='" + getIcon() + "'" +
            ", url='" + getUrl() + "'" +
            ", player=" + getPlayer() +
            ", team=" + getTeam() +
            ", tournament=" + getTournament() +
            "}";
    }
}
