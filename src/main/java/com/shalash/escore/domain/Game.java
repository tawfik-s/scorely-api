package com.shalash.escore.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * A Game.
 */
@Entity
@Table(name = "game")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Game implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "icon")
    private String icon;

    @Column(name = "icon_dark")
    private String iconDark;

    @Lob
    @Column(name = "description")
    private String description;

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "games")
    @JsonIgnoreProperties(
        value = { "achievements", "captain", "country", "tournaments", "games", "socialLinks", "matches", "players", "news" },
        allowSetters = true
    )
    private Set<Team> teams = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "games")
    @JsonIgnoreProperties(
        value = { "achievements", "country", "teams", "games", "tournaments", "socialLinks", "favoriteCharacters", "news", "lineups" },
        allowSetters = true
    )
    private Set<Player> players = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "games")
    @JsonIgnoreProperties(value = { "country", "games", "socialLinks", "teams", "players", "news" }, allowSetters = true)
    private Set<Tournament> tournaments = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "games")
    @JsonIgnoreProperties(value = { "games", "teams", "tournaments", "players", "transfers" }, allowSetters = true)
    private Set<News> news = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Game id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Game name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIcon() {
        return this.icon;
    }

    public Game icon(String icon) {
        this.setIcon(icon);
        return this;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getIconDark() {
        return this.iconDark;
    }

    public Game iconDark(String iconDark) {
        this.setIconDark(iconDark);
        return this;
    }

    public void setIconDark(String iconDark) {
        this.iconDark = iconDark;
    }

    public String getDescription() {
        return this.description;
    }

    public Game description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<Team> getTeams() {
        return this.teams;
    }

    public void setTeams(Set<Team> teams) {
        if (this.teams != null) {
            this.teams.forEach(i -> i.removeGame(this));
        }
        if (teams != null) {
            teams.forEach(i -> i.addGame(this));
        }
        this.teams = teams;
    }

    public Game teams(Set<Team> teams) {
        this.setTeams(teams);
        return this;
    }

    public Game addTeam(Team team) {
        this.teams.add(team);
        team.getGames().add(this);
        return this;
    }

    public Game removeTeam(Team team) {
        this.teams.remove(team);
        team.getGames().remove(this);
        return this;
    }

    public Set<Player> getPlayers() {
        return this.players;
    }

    public void setPlayers(Set<Player> players) {
        if (this.players != null) {
            this.players.forEach(i -> i.removeGame(this));
        }
        if (players != null) {
            players.forEach(i -> i.addGame(this));
        }
        this.players = players;
    }

    public Game players(Set<Player> players) {
        this.setPlayers(players);
        return this;
    }

    public Game addPlayer(Player player) {
        this.players.add(player);
        player.getGames().add(this);
        return this;
    }

    public Game removePlayer(Player player) {
        this.players.remove(player);
        player.getGames().remove(this);
        return this;
    }

    public Set<Tournament> getTournaments() {
        return this.tournaments;
    }

    public void setTournaments(Set<Tournament> tournaments) {
        if (this.tournaments != null) {
            this.tournaments.forEach(i -> i.removeGame(this));
        }
        if (tournaments != null) {
            tournaments.forEach(i -> i.addGame(this));
        }
        this.tournaments = tournaments;
    }

    public Game tournaments(Set<Tournament> tournaments) {
        this.setTournaments(tournaments);
        return this;
    }

    public Game addTournament(Tournament tournament) {
        this.tournaments.add(tournament);
        tournament.getGames().add(this);
        return this;
    }

    public Game removeTournament(Tournament tournament) {
        this.tournaments.remove(tournament);
        tournament.getGames().remove(this);
        return this;
    }

    public Set<News> getNews() {
        return this.news;
    }

    public void setNews(Set<News> news) {
        if (this.news != null) {
            this.news.forEach(i -> i.removeGame(this));
        }
        if (news != null) {
            news.forEach(i -> i.addGame(this));
        }
        this.news = news;
    }

    public Game news(Set<News> news) {
        this.setNews(news);
        return this;
    }

    public Game addNews(News news) {
        this.news.add(news);
        news.getGames().add(this);
        return this;
    }

    public Game removeNews(News news) {
        this.news.remove(news);
        news.getGames().remove(this);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Game)) {
            return false;
        }
        return getId() != null && getId().equals(((Game) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Game{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", icon='" + getIcon() + "'" +
            ", iconDark='" + getIconDark() + "'" +
            ", description='" + getDescription() + "'" +
            "}";
    }
}
