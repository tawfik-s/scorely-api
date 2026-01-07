package com.shalash.escore.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * A Lineup.
 */
@Entity
@Table(name = "lineup")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Lineup implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "tournament", "winningTeam", "teams" }, allowSetters = true)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "achievements", "captain", "country", "tournaments", "games", "socialLinks", "matches", "players", "news" },
        allowSetters = true
    )
    private Team team;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_lineup__player",
        joinColumns = @JoinColumn(name = "lineup_id"),
        inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    @JsonIgnoreProperties(
        value = { "achievements", "country", "teams", "games", "tournaments", "socialLinks", "favoriteCharacters", "news", "lineups" },
        allowSetters = true
    )
    private Set<Player> players = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Lineup id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Match getMatch() {
        return this.match;
    }

    public void setMatch(Match match) {
        this.match = match;
    }

    public Lineup match(Match match) {
        this.setMatch(match);
        return this;
    }

    public Team getTeam() {
        return this.team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Lineup team(Team team) {
        this.setTeam(team);
        return this;
    }

    public Set<Player> getPlayers() {
        return this.players;
    }

    public void setPlayers(Set<Player> players) {
        this.players = players;
    }

    public Lineup players(Set<Player> players) {
        this.setPlayers(players);
        return this;
    }

    public Lineup addPlayer(Player player) {
        this.players.add(player);
        return this;
    }

    public Lineup removePlayer(Player player) {
        this.players.remove(player);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Lineup)) {
            return false;
        }
        return getId() != null && getId().equals(((Lineup) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Lineup{" +
            "id=" + getId() +
            "}";
    }
}
