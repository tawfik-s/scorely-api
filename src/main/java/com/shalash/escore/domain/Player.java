package com.shalash.escore.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * A Player.
 */
@Entity
@Table(name = "player")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotNull
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @NotNull
    @Column(name = "nationality", nullable = false)
    private String nationality;

    @Column(name = "photo")
    private String photo;

    @Column(name = "photo_dark")
    private String photoDark;

    @Lob
    @Column(name = "images")
    private String images;

    @Lob
    @Column(name = "images_dark")
    private String imagesDark;

    @Column(name = "social_link")
    private String socialLink;

    @Column(name = "total_earnings", precision = 21, scale = 2)
    private BigDecimal totalEarnings;

    @Column(name = "main_game")
    private String mainGame;

    @Column(name = "number_of_achievements")
    private Integer numberOfAchievements;

    @Column(name = "market_value", precision = 21, scale = 2)
    private BigDecimal marketValue;

    @Column(name = "world_ranking")
    private Integer worldRanking;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "player")
    @JsonIgnoreProperties(value = { "tournament", "game", "player", "team" }, allowSetters = true)
    private Set<Achievement> achievements = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    private Country country;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rel_player__team", joinColumns = @JoinColumn(name = "player_id"), inverseJoinColumns = @JoinColumn(name = "team_id"))
    @JsonIgnoreProperties(
        value = { "achievements", "captain", "country", "tournaments", "games", "socialLinks", "matches", "players", "news" },
        allowSetters = true
    )
    private Set<Team> teams = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rel_player__game", joinColumns = @JoinColumn(name = "player_id"), inverseJoinColumns = @JoinColumn(name = "game_id"))
    @JsonIgnoreProperties(value = { "teams", "players", "tournaments", "news" }, allowSetters = true)
    private Set<Game> games = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_player__tournament",
        joinColumns = @JoinColumn(name = "player_id"),
        inverseJoinColumns = @JoinColumn(name = "tournament_id")
    )
    @JsonIgnoreProperties(value = { "country", "games", "socialLinks", "teams", "players", "news" }, allowSetters = true)
    private Set<Tournament> tournaments = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "player")
    @JsonIgnoreProperties(value = { "player", "team", "tournament" }, allowSetters = true)
    private Set<SocialLink> socialLinks = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "player")
    @JsonIgnoreProperties(value = { "player" }, allowSetters = true)
    private Set<FavoriteCharacter> favoriteCharacters = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "players")
    @JsonIgnoreProperties(value = { "games", "teams", "tournaments", "players", "transfers" }, allowSetters = true)
    private Set<News> news = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "players")
    @JsonIgnoreProperties(value = { "match", "team", "players" }, allowSetters = true)
    private Set<Lineup> lineups = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Player id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return this.firstName;
    }

    public Player firstName(String firstName) {
        this.setFirstName(firstName);
        return this;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return this.lastName;
    }

    public Player lastName(String lastName) {
        this.setLastName(lastName);
        return this;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public Player birthDate(LocalDate birthDate) {
        this.setBirthDate(birthDate);
        return this;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getNationality() {
        return this.nationality;
    }

    public Player nationality(String nationality) {
        this.setNationality(nationality);
        return this;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getPhoto() {
        return this.photo;
    }

    public Player photo(String photo) {
        this.setPhoto(photo);
        return this;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getPhotoDark() {
        return this.photoDark;
    }

    public Player photoDark(String photoDark) {
        this.setPhotoDark(photoDark);
        return this;
    }

    public void setPhotoDark(String photoDark) {
        this.photoDark = photoDark;
    }

    public String getImages() {
        return this.images;
    }

    public Player images(String images) {
        this.setImages(images);
        return this;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getImagesDark() {
        return this.imagesDark;
    }

    public Player imagesDark(String imagesDark) {
        this.setImagesDark(imagesDark);
        return this;
    }

    public void setImagesDark(String imagesDark) {
        this.imagesDark = imagesDark;
    }

    public String getSocialLink() {
        return this.socialLink;
    }

    public Player socialLink(String socialLink) {
        this.setSocialLink(socialLink);
        return this;
    }

    public void setSocialLink(String socialLink) {
        this.socialLink = socialLink;
    }

    public BigDecimal getTotalEarnings() {
        return this.totalEarnings;
    }

    public Player totalEarnings(BigDecimal totalEarnings) {
        this.setTotalEarnings(totalEarnings);
        return this;
    }

    public void setTotalEarnings(BigDecimal totalEarnings) {
        this.totalEarnings = totalEarnings;
    }

    public String getMainGame() {
        return this.mainGame;
    }

    public Player mainGame(String mainGame) {
        this.setMainGame(mainGame);
        return this;
    }

    public void setMainGame(String mainGame) {
        this.mainGame = mainGame;
    }

    public Integer getNumberOfAchievements() {
        return this.numberOfAchievements;
    }

    public Player numberOfAchievements(Integer numberOfAchievements) {
        this.setNumberOfAchievements(numberOfAchievements);
        return this;
    }

    public void setNumberOfAchievements(Integer numberOfAchievements) {
        this.numberOfAchievements = numberOfAchievements;
    }

    public BigDecimal getMarketValue() {
        return this.marketValue;
    }

    public Player marketValue(BigDecimal marketValue) {
        this.setMarketValue(marketValue);
        return this;
    }

    public void setMarketValue(BigDecimal marketValue) {
        this.marketValue = marketValue;
    }

    public Integer getWorldRanking() {
        return this.worldRanking;
    }

    public Player worldRanking(Integer worldRanking) {
        this.setWorldRanking(worldRanking);
        return this;
    }

    public void setWorldRanking(Integer worldRanking) {
        this.worldRanking = worldRanking;
    }

    public Set<Achievement> getAchievements() {
        return this.achievements;
    }

    public void setAchievements(Set<Achievement> achievements) {
        if (this.achievements != null) {
            this.achievements.forEach(i -> i.setPlayer(null));
        }
        if (achievements != null) {
            achievements.forEach(i -> i.setPlayer(this));
        }
        this.achievements = achievements;
    }

    public Player achievements(Set<Achievement> achievements) {
        this.setAchievements(achievements);
        return this;
    }

    public Player addAchievements(Achievement achievement) {
        this.achievements.add(achievement);
        achievement.setPlayer(this);
        return this;
    }

    public Player removeAchievements(Achievement achievement) {
        this.achievements.remove(achievement);
        achievement.setPlayer(null);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public Player country(Country country) {
        this.setCountry(country);
        return this;
    }

    public Set<Team> getTeams() {
        return this.teams;
    }

    public void setTeams(Set<Team> teams) {
        this.teams = teams;
    }

    public Player teams(Set<Team> teams) {
        this.setTeams(teams);
        return this;
    }

    public Player addTeam(Team team) {
        this.teams.add(team);
        return this;
    }

    public Player removeTeam(Team team) {
        this.teams.remove(team);
        return this;
    }

    public Set<Game> getGames() {
        return this.games;
    }

    public void setGames(Set<Game> games) {
        this.games = games;
    }

    public Player games(Set<Game> games) {
        this.setGames(games);
        return this;
    }

    public Player addGame(Game game) {
        this.games.add(game);
        return this;
    }

    public Player removeGame(Game game) {
        this.games.remove(game);
        return this;
    }

    public Set<Tournament> getTournaments() {
        return this.tournaments;
    }

    public void setTournaments(Set<Tournament> tournaments) {
        this.tournaments = tournaments;
    }

    public Player tournaments(Set<Tournament> tournaments) {
        this.setTournaments(tournaments);
        return this;
    }

    public Player addTournament(Tournament tournament) {
        this.tournaments.add(tournament);
        return this;
    }

    public Player removeTournament(Tournament tournament) {
        this.tournaments.remove(tournament);
        return this;
    }

    public Set<SocialLink> getSocialLinks() {
        return this.socialLinks;
    }

    public void setSocialLinks(Set<SocialLink> socialLinks) {
        if (this.socialLinks != null) {
            this.socialLinks.forEach(i -> i.setPlayer(null));
        }
        if (socialLinks != null) {
            socialLinks.forEach(i -> i.setPlayer(this));
        }
        this.socialLinks = socialLinks;
    }

    public Player socialLinks(Set<SocialLink> socialLinks) {
        this.setSocialLinks(socialLinks);
        return this;
    }

    public Player addSocialLinks(SocialLink socialLink) {
        this.socialLinks.add(socialLink);
        socialLink.setPlayer(this);
        return this;
    }

    public Player removeSocialLinks(SocialLink socialLink) {
        this.socialLinks.remove(socialLink);
        socialLink.setPlayer(null);
        return this;
    }

    public Set<FavoriteCharacter> getFavoriteCharacters() {
        return this.favoriteCharacters;
    }

    public void setFavoriteCharacters(Set<FavoriteCharacter> favoriteCharacters) {
        if (this.favoriteCharacters != null) {
            this.favoriteCharacters.forEach(i -> i.setPlayer(null));
        }
        if (favoriteCharacters != null) {
            favoriteCharacters.forEach(i -> i.setPlayer(this));
        }
        this.favoriteCharacters = favoriteCharacters;
    }

    public Player favoriteCharacters(Set<FavoriteCharacter> favoriteCharacters) {
        this.setFavoriteCharacters(favoriteCharacters);
        return this;
    }

    public Player addFavoriteCharacters(FavoriteCharacter favoriteCharacter) {
        this.favoriteCharacters.add(favoriteCharacter);
        favoriteCharacter.setPlayer(this);
        return this;
    }

    public Player removeFavoriteCharacters(FavoriteCharacter favoriteCharacter) {
        this.favoriteCharacters.remove(favoriteCharacter);
        favoriteCharacter.setPlayer(null);
        return this;
    }

    public Set<News> getNews() {
        return this.news;
    }

    public void setNews(Set<News> news) {
        if (this.news != null) {
            this.news.forEach(i -> i.removePlayer(this));
        }
        if (news != null) {
            news.forEach(i -> i.addPlayer(this));
        }
        this.news = news;
    }

    public Player news(Set<News> news) {
        this.setNews(news);
        return this;
    }

    public Player addNews(News news) {
        this.news.add(news);
        news.getPlayers().add(this);
        return this;
    }

    public Player removeNews(News news) {
        this.news.remove(news);
        news.getPlayers().remove(this);
        return this;
    }

    public Set<Lineup> getLineups() {
        return this.lineups;
    }

    public void setLineups(Set<Lineup> lineups) {
        if (this.lineups != null) {
            this.lineups.forEach(i -> i.removePlayer(this));
        }
        if (lineups != null) {
            lineups.forEach(i -> i.addPlayer(this));
        }
        this.lineups = lineups;
    }

    public Player lineups(Set<Lineup> lineups) {
        this.setLineups(lineups);
        return this;
    }

    public Player addLineup(Lineup lineup) {
        this.lineups.add(lineup);
        lineup.getPlayers().add(this);
        return this;
    }

    public Player removeLineup(Lineup lineup) {
        this.lineups.remove(lineup);
        lineup.getPlayers().remove(this);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Player)) {
            return false;
        }
        return getId() != null && getId().equals(((Player) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Player{" +
            "id=" + getId() +
            ", firstName='" + getFirstName() + "'" +
            ", lastName='" + getLastName() + "'" +
            ", birthDate='" + getBirthDate() + "'" +
            ", nationality='" + getNationality() + "'" +
            ", photo='" + getPhoto() + "'" +
            ", photoDark='" + getPhotoDark() + "'" +
            ", images='" + getImages() + "'" +
            ", imagesDark='" + getImagesDark() + "'" +
            ", socialLink='" + getSocialLink() + "'" +
            ", totalEarnings=" + getTotalEarnings() +
            ", mainGame='" + getMainGame() + "'" +
            ", numberOfAchievements=" + getNumberOfAchievements() +
            ", marketValue=" + getMarketValue() +
            ", worldRanking=" + getWorldRanking() +
            "}";
    }
}
