package com.shalash.escore.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * A Team.
 */
@Entity
@Table(name = "team")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Team implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "region")
    private String region;

    @Column(name = "logo")
    private String logo;

    @Column(name = "logo_dark")
    private String logoDark;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "founded_date")
    private LocalDate foundedDate;

    @Column(name = "world_ranking")
    private Integer worldRanking;

    @Column(name = "number_of_achievements")
    private Integer numberOfAchievements;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "team")
    @JsonIgnoreProperties(value = { "tournament", "game", "player", "team" }, allowSetters = true)
    private Set<Achievement> achievements = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "achievements", "country", "teams", "games", "tournaments", "socialLinks", "favoriteCharacters", "news", "lineups" },
        allowSetters = true
    )
    private Player captain;

    @ManyToOne(fetch = FetchType.LAZY)
    private Country country;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_team__tournament",
        joinColumns = @JoinColumn(name = "team_id"),
        inverseJoinColumns = @JoinColumn(name = "tournament_id")
    )
    @JsonIgnoreProperties(value = { "country", "games", "socialLinks", "teams", "players", "news" }, allowSetters = true)
    private Set<Tournament> tournaments = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rel_team__game", joinColumns = @JoinColumn(name = "team_id"), inverseJoinColumns = @JoinColumn(name = "game_id"))
    @JsonIgnoreProperties(value = { "teams", "players", "tournaments", "news" }, allowSetters = true)
    private Set<Game> games = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "team")
    @JsonIgnoreProperties(value = { "player", "team", "tournament" }, allowSetters = true)
    private Set<SocialLink> socialLinks = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "teams")
    @JsonIgnoreProperties(value = { "tournament", "winningTeam", "teams" }, allowSetters = true)
    private Set<Match> matches = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "teams")
    @JsonIgnoreProperties(
        value = { "achievements", "country", "teams", "games", "tournaments", "socialLinks", "favoriteCharacters", "news", "lineups" },
        allowSetters = true
    )
    private Set<Player> players = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "teams")
    @JsonIgnoreProperties(value = { "games", "teams", "tournaments", "players", "transfers" }, allowSetters = true)
    private Set<News> news = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Team id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Team name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegion() {
        return this.region;
    }

    public Team region(String region) {
        this.setRegion(region);
        return this;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getLogo() {
        return this.logo;
    }

    public Team logo(String logo) {
        this.setLogo(logo);
        return this;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getLogoDark() {
        return this.logoDark;
    }

    public Team logoDark(String logoDark) {
        this.setLogoDark(logoDark);
        return this;
    }

    public void setLogoDark(String logoDark) {
        this.logoDark = logoDark;
    }

    public String getDescription() {
        return this.description;
    }

    public Team description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getFoundedDate() {
        return this.foundedDate;
    }

    public Team foundedDate(LocalDate foundedDate) {
        this.setFoundedDate(foundedDate);
        return this;
    }

    public void setFoundedDate(LocalDate foundedDate) {
        this.foundedDate = foundedDate;
    }

    public Integer getWorldRanking() {
        return this.worldRanking;
    }

    public Team worldRanking(Integer worldRanking) {
        this.setWorldRanking(worldRanking);
        return this;
    }

    public void setWorldRanking(Integer worldRanking) {
        this.worldRanking = worldRanking;
    }

    public Integer getNumberOfAchievements() {
        return this.numberOfAchievements;
    }

    public Team numberOfAchievements(Integer numberOfAchievements) {
        this.setNumberOfAchievements(numberOfAchievements);
        return this;
    }

    public void setNumberOfAchievements(Integer numberOfAchievements) {
        this.numberOfAchievements = numberOfAchievements;
    }

    public Set<Achievement> getAchievements() {
        return this.achievements;
    }

    public void setAchievements(Set<Achievement> achievements) {
        if (this.achievements != null) {
            this.achievements.forEach(i -> i.setTeam(null));
        }
        if (achievements != null) {
            achievements.forEach(i -> i.setTeam(this));
        }
        this.achievements = achievements;
    }

    public Team achievements(Set<Achievement> achievements) {
        this.setAchievements(achievements);
        return this;
    }

    public Team addAchievements(Achievement achievement) {
        this.achievements.add(achievement);
        achievement.setTeam(this);
        return this;
    }

    public Team removeAchievements(Achievement achievement) {
        this.achievements.remove(achievement);
        achievement.setTeam(null);
        return this;
    }

    public Player getCaptain() {
        return this.captain;
    }

    public void setCaptain(Player player) {
        this.captain = player;
    }

    public Team captain(Player player) {
        this.setCaptain(player);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public Team country(Country country) {
        this.setCountry(country);
        return this;
    }

    public Set<Tournament> getTournaments() {
        return this.tournaments;
    }

    public void setTournaments(Set<Tournament> tournaments) {
        this.tournaments = tournaments;
    }

    public Team tournaments(Set<Tournament> tournaments) {
        this.setTournaments(tournaments);
        return this;
    }

    public Team addTournament(Tournament tournament) {
        this.tournaments.add(tournament);
        return this;
    }

    public Team removeTournament(Tournament tournament) {
        this.tournaments.remove(tournament);
        return this;
    }

    public Set<Game> getGames() {
        return this.games;
    }

    public void setGames(Set<Game> games) {
        this.games = games;
    }

    public Team games(Set<Game> games) {
        this.setGames(games);
        return this;
    }

    public Team addGame(Game game) {
        this.games.add(game);
        return this;
    }

    public Team removeGame(Game game) {
        this.games.remove(game);
        return this;
    }

    public Set<SocialLink> getSocialLinks() {
        return this.socialLinks;
    }

    public void setSocialLinks(Set<SocialLink> socialLinks) {
        if (this.socialLinks != null) {
            this.socialLinks.forEach(i -> i.setTeam(null));
        }
        if (socialLinks != null) {
            socialLinks.forEach(i -> i.setTeam(this));
        }
        this.socialLinks = socialLinks;
    }

    public Team socialLinks(Set<SocialLink> socialLinks) {
        this.setSocialLinks(socialLinks);
        return this;
    }

    public Team addSocialLinks(SocialLink socialLink) {
        this.socialLinks.add(socialLink);
        socialLink.setTeam(this);
        return this;
    }

    public Team removeSocialLinks(SocialLink socialLink) {
        this.socialLinks.remove(socialLink);
        socialLink.setTeam(null);
        return this;
    }

    public Set<Match> getMatches() {
        return this.matches;
    }

    public void setMatches(Set<Match> matches) {
        if (this.matches != null) {
            this.matches.forEach(i -> i.removeTeam(this));
        }
        if (matches != null) {
            matches.forEach(i -> i.addTeam(this));
        }
        this.matches = matches;
    }

    public Team matches(Set<Match> matches) {
        this.setMatches(matches);
        return this;
    }

    public Team addMatch(Match match) {
        this.matches.add(match);
        match.getTeams().add(this);
        return this;
    }

    public Team removeMatch(Match match) {
        this.matches.remove(match);
        match.getTeams().remove(this);
        return this;
    }

    public Set<Player> getPlayers() {
        return this.players;
    }

    public void setPlayers(Set<Player> players) {
        if (this.players != null) {
            this.players.forEach(i -> i.removeTeam(this));
        }
        if (players != null) {
            players.forEach(i -> i.addTeam(this));
        }
        this.players = players;
    }

    public Team players(Set<Player> players) {
        this.setPlayers(players);
        return this;
    }

    public Team addPlayer(Player player) {
        this.players.add(player);
        player.getTeams().add(this);
        return this;
    }

    public Team removePlayer(Player player) {
        this.players.remove(player);
        player.getTeams().remove(this);
        return this;
    }

    public Set<News> getNews() {
        return this.news;
    }

    public void setNews(Set<News> news) {
        if (this.news != null) {
            this.news.forEach(i -> i.removeTeam(this));
        }
        if (news != null) {
            news.forEach(i -> i.addTeam(this));
        }
        this.news = news;
    }

    public Team news(Set<News> news) {
        this.setNews(news);
        return this;
    }

    public Team addNews(News news) {
        this.news.add(news);
        news.getTeams().add(this);
        return this;
    }

    public Team removeNews(News news) {
        this.news.remove(news);
        news.getTeams().remove(this);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Team)) {
            return false;
        }
        return getId() != null && getId().equals(((Team) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Team{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", region='" + getRegion() + "'" +
            ", logo='" + getLogo() + "'" +
            ", logoDark='" + getLogoDark() + "'" +
            ", description='" + getDescription() + "'" +
            ", foundedDate='" + getFoundedDate() + "'" +
            ", worldRanking=" + getWorldRanking() +
            ", numberOfAchievements=" + getNumberOfAchievements() +
            "}";
    }
}
