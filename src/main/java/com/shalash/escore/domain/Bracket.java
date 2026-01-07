package com.shalash.escore.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.shalash.escore.domain.enumeration.BracketType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;

/**
 * A Bracket.
 */
@Entity
@Table(name = "bracket")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Bracket implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Lob
    @Column(name = "bracket_data", nullable = false)
    private String bracketData;

    @Enumerated(EnumType.STRING)
    @Column(name = "bracket_type")
    private BracketType bracketType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "country", "games", "socialLinks", "teams", "players", "news" }, allowSetters = true)
    private Tournament tournament;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Bracket id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBracketData() {
        return this.bracketData;
    }

    public Bracket bracketData(String bracketData) {
        this.setBracketData(bracketData);
        return this;
    }

    public void setBracketData(String bracketData) {
        this.bracketData = bracketData;
    }

    public BracketType getBracketType() {
        return this.bracketType;
    }

    public Bracket bracketType(BracketType bracketType) {
        this.setBracketType(bracketType);
        return this;
    }

    public void setBracketType(BracketType bracketType) {
        this.bracketType = bracketType;
    }

    public Tournament getTournament() {
        return this.tournament;
    }

    public void setTournament(Tournament tournament) {
        this.tournament = tournament;
    }

    public Bracket tournament(Tournament tournament) {
        this.setTournament(tournament);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Bracket)) {
            return false;
        }
        return getId() != null && getId().equals(((Bracket) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Bracket{" +
            "id=" + getId() +
            ", bracketData='" + getBracketData() + "'" +
            ", bracketType='" + getBracketType() + "'" +
            "}";
    }
}
