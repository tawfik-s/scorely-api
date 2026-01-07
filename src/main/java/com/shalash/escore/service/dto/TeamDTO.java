package com.shalash.escore.service.dto;

import jakarta.persistence.Lob;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.shalash.escore.domain.Team} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TeamDTO implements Serializable {

    private Long id;

    private String name;

    private Integer numberOfFollowers;

    public Boolean getSubscribed() {
        return subscribed;
    }

    public void setSubscribed(Boolean subscribed) {
        this.subscribed = subscribed;
    }

    private Boolean subscribed;

    private String region;

    private String logo;

    private String logoDark;

    @Lob
    private String description;

    private LocalDate foundedDate;

    private Integer worldRanking;

    private Integer numberOfAchievements;

    private PlayerDTO captain;

    private CountryDTO country;

    private Set<TournamentDTO> tournaments = new HashSet<>();

    private Set<GameDTO> games = new HashSet<>();

    private Set<MatchDTO> matches = new HashSet<>();

    private Set<PlayerDTO> players = new HashSet<>();

    private Set<NewsDTO> news = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getLogoDark() {
        return logoDark;
    }

    public void setLogoDark(String logoDark) {
        this.logoDark = logoDark;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getFoundedDate() {
        return foundedDate;
    }

    public void setFoundedDate(LocalDate foundedDate) {
        this.foundedDate = foundedDate;
    }

    public Integer getWorldRanking() {
        return worldRanking;
    }

    public void setWorldRanking(Integer worldRanking) {
        this.worldRanking = worldRanking;
    }

    public Integer getNumberOfAchievements() {
        return numberOfAchievements;
    }

    public void setNumberOfAchievements(Integer numberOfAchievements) {
        this.numberOfAchievements = numberOfAchievements;
    }

    public PlayerDTO getCaptain() {
        return captain;
    }

    public void setCaptain(PlayerDTO captain) {
        this.captain = captain;
    }

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    public Set<TournamentDTO> getTournaments() {
        return tournaments;
    }

    public void setTournaments(Set<TournamentDTO> tournaments) {
        this.tournaments = tournaments;
    }

    public Set<GameDTO> getGames() {
        return games;
    }

    public void setGames(Set<GameDTO> games) {
        this.games = games;
    }

    public Set<MatchDTO> getMatches() {
        return matches;
    }

    public void setMatches(Set<MatchDTO> matches) {
        this.matches = matches;
    }

    public Set<PlayerDTO> getPlayers() {
        return players;
    }

    public void setPlayers(Set<PlayerDTO> players) {
        this.players = players;
    }

    public Set<NewsDTO> getNews() {
        return news;
    }

    public void setNews(Set<NewsDTO> news) {
        this.news = news;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TeamDTO)) {
            return false;
        }

        TeamDTO teamDTO = (TeamDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, teamDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TeamDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", region='" + getRegion() + "'" +
            ", logo='" + getLogo() + "'" +
            ", logoDark='" + getLogoDark() + "'" +
            ", description='" + getDescription() + "'" +
            ", foundedDate='" + getFoundedDate() + "'" +
            ", worldRanking=" + getWorldRanking() +
            ", numberOfAchievements=" + getNumberOfAchievements() +
            ", captain=" + getCaptain() +
            ", country=" + getCountry() +
            ", tournaments=" + getTournaments() +
            ", games=" + getGames() +
            ", matches=" + getMatches() +
            ", players=" + getPlayers() +
            ", news=" + getNews() +
            "}";
    }

    public Integer getNumberOfFollowers() {
        return numberOfFollowers;
    }

    public void setNumberOfFollowers(Integer numberOfFollowers) {
        this.numberOfFollowers = numberOfFollowers;
    }
}
