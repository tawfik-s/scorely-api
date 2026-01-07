package com.shalash.escore.service.dto;

import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.shalash.escore.domain.Standing} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class StandingDTO implements Serializable {

    private Long id;

    private Integer wins;

    private Integer losses;

    private Integer draws;

    private Integer points;

    private Integer position;

    private TeamDTO team;

    private TournamentDTO tournament;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWins() {
        return wins;
    }

    public void setWins(Integer wins) {
        this.wins = wins;
    }

    public Integer getLosses() {
        return losses;
    }

    public void setLosses(Integer losses) {
        this.losses = losses;
    }

    public Integer getDraws() {
        return draws;
    }

    public void setDraws(Integer draws) {
        this.draws = draws;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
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
        if (!(o instanceof StandingDTO)) {
            return false;
        }

        StandingDTO standingDTO = (StandingDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, standingDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "StandingDTO{" +
            "id=" + getId() +
            ", wins=" + getWins() +
            ", losses=" + getLosses() +
            ", draws=" + getDraws() +
            ", points=" + getPoints() +
            ", position=" + getPosition() +
            ", team=" + getTeam() +
            ", tournament=" + getTournament() +
            "}";
    }
}
