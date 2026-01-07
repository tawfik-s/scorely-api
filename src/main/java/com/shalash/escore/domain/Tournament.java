package com.shalash.escore.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.shalash.escore.domain.enumeration.TournamentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * A Tournament.
 */
@Entity
@Table(name = "tournament")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Tournament implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "organizer")
    private String organizer;

    @Column(name = "start_date")
    private ZonedDateTime startDate;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "end_date")
    private ZonedDateTime endDate;

    @Column(name = "venue")
    private String venue;

    @Column(name = "prize_pool", precision = 21, scale = 2)
    private BigDecimal prizePool;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TournamentStatus status;

    @Lob
    @Column(name = "social_link")
    private String socialLink;

    @Column(name = "logo")
    private String logo;

    @Column(name = "logo_dark")
    private String logoDark;

    @NotNull
    @Column(name = "winning_points", nullable = false)
    private Integer winningPoints;

    @NotNull
    @Column(name = "losing_points", nullable = false)
    private Integer losingPoints;

    @NotNull
    @Column(name = "draw_points", nullable = false)
    private Integer drawPoints;

    @ManyToOne(fetch = FetchType.LAZY)
    private Country country;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_tournament__game",
        joinColumns = @JoinColumn(name = "tournament_id"),
        inverseJoinColumns = @JoinColumn(name = "game_id")
    )
    @JsonIgnoreProperties(value = { "teams", "players", "tournaments", "news" }, allowSetters = true)
    private Set<Game> games = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "tournament")
    @JsonIgnoreProperties(value = { "player", "team", "tournament" }, allowSetters = true)
    private Set<SocialLink> socialLinks = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "tournaments")
    @JsonIgnoreProperties(
        value = { "achievements", "captain", "country", "tournaments", "games", "socialLinks", "matches", "players", "news" },
        allowSetters = true
    )
    private Set<Team> teams = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "tournaments")
    @JsonIgnoreProperties(
        value = { "achievements", "country", "teams", "games", "tournaments", "socialLinks", "favoriteCharacters", "news", "lineups" },
        allowSetters = true
    )
    private Set<Player> players = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "tournaments")
    @JsonIgnoreProperties(value = { "games", "teams", "tournaments", "players", "transfers" }, allowSetters = true)
    private Set<News> news = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Tournament id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Tournament name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOrganizer() {
        return this.organizer;
    }

    public Tournament organizer(String organizer) {
        this.setOrganizer(organizer);
        return this;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    public ZonedDateTime getStartDate() {
        return this.startDate;
    }

    public Tournament startDate(ZonedDateTime startDate) {
        this.setStartDate(startDate);
        return this;
    }

    public void setStartDate(ZonedDateTime startDate) {
        this.startDate = startDate;
    }

    public String getDescription() {
        return this.description;
    }

    public Tournament description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ZonedDateTime getEndDate() {
        return this.endDate;
    }

    public Tournament endDate(ZonedDateTime endDate) {
        this.setEndDate(endDate);
        return this;
    }

    public void setEndDate(ZonedDateTime endDate) {
        this.endDate = endDate;
    }

    public String getVenue() {
        return this.venue;
    }

    public Tournament venue(String venue) {
        this.setVenue(venue);
        return this;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public BigDecimal getPrizePool() {
        return this.prizePool;
    }

    public Tournament prizePool(BigDecimal prizePool) {
        this.setPrizePool(prizePool);
        return this;
    }

    public void setPrizePool(BigDecimal prizePool) {
        this.prizePool = prizePool;
    }

    public TournamentStatus getStatus() {
        return this.status;
    }

    public Tournament status(TournamentStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(TournamentStatus status) {
        this.status = status;
    }

    public String getSocialLink() {
        return this.socialLink;
    }

    public Tournament socialLink(String socialLink) {
        this.setSocialLink(socialLink);
        return this;
    }

    public void setSocialLink(String socialLink) {
        this.socialLink = socialLink;
    }

    public String getLogo() {
        return this.logo;
    }

    public Tournament logo(String logo) {
        this.setLogo(logo);
        return this;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getLogoDark() {
        return this.logoDark;
    }

    public Tournament logoDark(String logoDark) {
        this.setLogoDark(logoDark);
        return this;
    }

    public void setLogoDark(String logoDark) {
        this.logoDark = logoDark;
    }

    public Integer getWinningPoints() {
        return this.winningPoints;
    }

    public Tournament winningPoints(Integer winningPoints) {
        this.setWinningPoints(winningPoints);
        return this;
    }

    public void setWinningPoints(Integer winningPoints) {
        this.winningPoints = winningPoints;
    }

    public Integer getLosingPoints() {
        return this.losingPoints;
    }

    public Tournament losingPoints(Integer losingPoints) {
        this.setLosingPoints(losingPoints);
        return this;
    }

    public void setLosingPoints(Integer losingPoints) {
        this.losingPoints = losingPoints;
    }

    public Integer getDrawPoints() {
        return this.drawPoints;
    }

    public Tournament drawPoints(Integer drawPoints) {
        this.setDrawPoints(drawPoints);
        return this;
    }

    public void setDrawPoints(Integer drawPoints) {
        this.drawPoints = drawPoints;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public Tournament country(Country country) {
        this.setCountry(country);
        return this;
    }

    public Set<Game> getGames() {
        return this.games;
    }

    public void setGames(Set<Game> games) {
        this.games = games;
    }

    public Tournament games(Set<Game> games) {
        this.setGames(games);
        return this;
    }

    public Tournament addGame(Game game) {
        this.games.add(game);
        return this;
    }

    public Tournament removeGame(Game game) {
        this.games.remove(game);
        return this;
    }

    public Set<SocialLink> getSocialLinks() {
        return this.socialLinks;
    }

    public void setSocialLinks(Set<SocialLink> socialLinks) {
        if (this.socialLinks != null) {
            this.socialLinks.forEach(i -> i.setTournament(null));
        }
        if (socialLinks != null) {
            socialLinks.forEach(i -> i.setTournament(this));
        }
        this.socialLinks = socialLinks;
    }

    public Tournament socialLinks(Set<SocialLink> socialLinks) {
        this.setSocialLinks(socialLinks);
        return this;
    }

    public Tournament addSocialLinks(SocialLink socialLink) {
        this.socialLinks.add(socialLink);
        socialLink.setTournament(this);
        return this;
    }

    public Tournament removeSocialLinks(SocialLink socialLink) {
        this.socialLinks.remove(socialLink);
        socialLink.setTournament(null);
        return this;
    }

    public Set<Team> getTeams() {
        return this.teams;
    }

    public void setTeams(Set<Team> teams) {
        if (this.teams != null) {
            this.teams.forEach(i -> i.removeTournament(this));
        }
        if (teams != null) {
            teams.forEach(i -> i.addTournament(this));
        }
        this.teams = teams;
    }

    public Tournament teams(Set<Team> teams) {
        this.setTeams(teams);
        return this;
    }

    public Tournament addTeam(Team team) {
        this.teams.add(team);
        team.getTournaments().add(this);
        return this;
    }

    public Tournament removeTeam(Team team) {
        this.teams.remove(team);
        team.getTournaments().remove(this);
        return this;
    }

    public Set<Player> getPlayers() {
        return this.players;
    }

    public void setPlayers(Set<Player> players) {
        if (this.players != null) {
            this.players.forEach(i -> i.removeTournament(this));
        }
        if (players != null) {
            players.forEach(i -> i.addTournament(this));
        }
        this.players = players;
    }

    public Tournament players(Set<Player> players) {
        this.setPlayers(players);
        return this;
    }

    public Tournament addPlayer(Player player) {
        this.players.add(player);
        player.getTournaments().add(this);
        return this;
    }

    public Tournament removePlayer(Player player) {
        this.players.remove(player);
        player.getTournaments().remove(this);
        return this;
    }

    public Set<News> getNews() {
        return this.news;
    }

    public void setNews(Set<News> news) {
        if (this.news != null) {
            this.news.forEach(i -> i.removeTournament(this));
        }
        if (news != null) {
            news.forEach(i -> i.addTournament(this));
        }
        this.news = news;
    }

    public Tournament news(Set<News> news) {
        this.setNews(news);
        return this;
    }

    public Tournament addNews(News news) {
        this.news.add(news);
        news.getTournaments().add(this);
        return this;
    }

    public Tournament removeNews(News news) {
        this.news.remove(news);
        news.getTournaments().remove(this);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tournament)) {
            return false;
        }
        return getId() != null && getId().equals(((Tournament) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Tournament{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", organizer='" + getOrganizer() + "'" +
            ", startDate='" + getStartDate() + "'" +
            ", description='" + getDescription() + "'" +
            ", endDate='" + getEndDate() + "'" +
            ", venue='" + getVenue() + "'" +
            ", prizePool=" + getPrizePool() +
            ", status='" + getStatus() + "'" +
            ", socialLink='" + getSocialLink() + "'" +
            ", logo='" + getLogo() + "'" +
            ", logoDark='" + getLogoDark() + "'" +
            ", winningPoints=" + getWinningPoints() +
            ", losingPoints=" + getLosingPoints() +
            ", drawPoints=" + getDrawPoints() +
            "}";
    }
}
