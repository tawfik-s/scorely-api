package com.shalash.escore.service.dto;

import com.shalash.escore.domain.enumeration.BracketType;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.shalash.escore.domain.Bracket} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BracketDTO implements Serializable {

    private Long id;

    @Lob
    private String bracketData;

    private BracketType bracketType;

    private TournamentDTO tournament;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBracketData() {
        return bracketData;
    }

    public void setBracketData(String bracketData) {
        this.bracketData = bracketData;
    }

    public BracketType getBracketType() {
        return bracketType;
    }

    public void setBracketType(BracketType bracketType) {
        this.bracketType = bracketType;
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
        if (!(o instanceof BracketDTO)) {
            return false;
        }

        BracketDTO bracketDTO = (BracketDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, bracketDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BracketDTO{" +
            "id=" + getId() +
            ", bracketData='" + getBracketData() + "'" +
            ", bracketType='" + getBracketType() + "'" +
            ", tournament=" + getTournament() +
            "}";
    }
}
