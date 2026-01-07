package com.shalash.escore.service.dto;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.shalash.escore.domain.Lineup} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LineupDTO implements Serializable {

    private Long id;

    private MatchDTO match;

    private TeamDTO team;

    private Set<PlayerDTO> players = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MatchDTO getMatch() {
        return match;
    }

    public void setMatch(MatchDTO match) {
        this.match = match;
    }

    public TeamDTO getTeam() {
        return team;
    }

    public void setTeam(TeamDTO team) {
        this.team = team;
    }

    public Set<PlayerDTO> getPlayers() {
        return players;
    }

    public void setPlayers(Set<PlayerDTO> players) {
        this.players = players;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LineupDTO)) {
            return false;
        }

        LineupDTO lineupDTO = (LineupDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, lineupDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LineupDTO{" +
            "id=" + getId() +
            ", match=" + getMatch() +
            ", team=" + getTeam() +
            ", players=" + getPlayers() +
            "}";
    }
}
