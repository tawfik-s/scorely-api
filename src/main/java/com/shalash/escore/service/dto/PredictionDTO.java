package com.shalash.escore.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * A DTO for the {@link com.shalash.escore.domain.Prediction} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PredictionDTO implements Serializable {

    private Long id;

    @NotNull
    private ZonedDateTime votedAt;

    private UserDTO user;

    private MatchDTO match;

    private TeamDTO team;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ZonedDateTime getVotedAt() {
        return votedAt;
    }

    public void setVotedAt(ZonedDateTime votedAt) {
        this.votedAt = votedAt;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PredictionDTO)) {
            return false;
        }

        PredictionDTO predictionDTO = (PredictionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, predictionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PredictionDTO{" +
            "id=" + getId() +
            ", votedAt='" + getVotedAt() + "'" +
            ", user=" + getUser() +
            ", match=" + getMatch() +
            ", team=" + getTeam() +
            "}";
    }
}
