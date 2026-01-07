package com.shalash.escore.service.dto;

import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import lombok.Data;

/**
 * A DTO for the {@link com.shalash.escore.domain.Player} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PlayerDTO implements Serializable {

    private Long id;

    @NotNull
    private String firstName;

    @NotNull
    private String lastName;

    private Integer numberOfFollowers;

    public Boolean getSubscribed() {
        return subscribed;
    }

    public void setSubscribed(Boolean subscribed) {
        this.subscribed = subscribed;
    }

    private Boolean subscribed;

    private LocalDate birthDate;

    @NotNull
    private String nationality;

    private String photo;

    private String photoDark;

    @Lob
    private String images;

    @Lob
    private String imagesDark;

    private String socialLink;

    private BigDecimal totalEarnings;

    private String mainGame;

    private Integer numberOfAchievements;

    private BigDecimal marketValue;

    private Integer worldRanking;

    private CountryDTO country;

    private Set<TeamDTO> teams = new HashSet<>();

    private Set<GameDTO> games = new HashSet<>();

    private Set<TournamentDTO> tournaments = new HashSet<>();

    private Set<NewsDTO> news = new HashSet<>();

    private Set<LineupDTO> lineups = new HashSet<>();

    private Set<FavoriteCharacterDTO> favoriteCharacters = new HashSet<>();

    private Set<SocialLinkDTO> socialLinks = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getPhotoDark() {
        return photoDark;
    }

    public void setPhotoDark(String photoDark) {
        this.photoDark = photoDark;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getImagesDark() {
        return imagesDark;
    }

    public void setImagesDark(String imagesDark) {
        this.imagesDark = imagesDark;
    }

    public String getSocialLink() {
        return socialLink;
    }

    public void setSocialLink(String socialLink) {
        this.socialLink = socialLink;
    }

    public BigDecimal getTotalEarnings() {
        return totalEarnings;
    }

    public void setTotalEarnings(BigDecimal totalEarnings) {
        this.totalEarnings = totalEarnings;
    }

    public String getMainGame() {
        return mainGame;
    }

    public void setMainGame(String mainGame) {
        this.mainGame = mainGame;
    }

    public Integer getNumberOfAchievements() {
        return numberOfAchievements;
    }

    public void setNumberOfAchievements(Integer numberOfAchievements) {
        this.numberOfAchievements = numberOfAchievements;
    }

    public BigDecimal getMarketValue() {
        return marketValue;
    }

    public void setMarketValue(BigDecimal marketValue) {
        this.marketValue = marketValue;
    }

    public Integer getWorldRanking() {
        return worldRanking;
    }

    public void setWorldRanking(Integer worldRanking) {
        this.worldRanking = worldRanking;
    }

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    public Set<TeamDTO> getTeams() {
        return teams;
    }

    public void setTeams(Set<TeamDTO> teams) {
        this.teams = teams;
    }

    public Set<GameDTO> getGames() {
        return games;
    }

    public void setGames(Set<GameDTO> games) {
        this.games = games;
    }

    public Set<TournamentDTO> getTournaments() {
        return tournaments;
    }

    public void setTournaments(Set<TournamentDTO> tournaments) {
        this.tournaments = tournaments;
    }

    public Set<NewsDTO> getNews() {
        return news;
    }

    public void setNews(Set<NewsDTO> news) {
        this.news = news;
    }

    public Set<LineupDTO> getLineups() {
        return lineups;
    }

    public void setLineups(Set<LineupDTO> lineups) {
        this.lineups = lineups;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlayerDTO)) {
            return false;
        }

        PlayerDTO playerDTO = (PlayerDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, playerDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PlayerDTO{" +
            "id=" + getId() +
            ", firstName='" + getFirstName() + "'" +
            ", lastName='" + getLastName() + "'" +
            ", birthDate='" + getBirthDate() + "'" +
            ", nationality='" + getNationality() + "'" +
            ", photo='" + getPhoto() + "'" +
            ", photoDark='" + getPhotoDark() + "'" +
            ", images='" + getImages() + "'" +
            ", imagesDark='" + getImagesDark() + "'" +
            ", totalEarnings=" + getTotalEarnings() +
            ", mainGame='" + getMainGame() + "'" +
            ", numberOfAchievements=" + getNumberOfAchievements() +
            ", marketValue=" + getMarketValue() +
            ", worldRanking=" + getWorldRanking() +
            ", country=" + getCountry() +
            ", teams=" + getTeams() +
            ", games=" + getGames() +
            ", tournaments=" + getTournaments() +
            ", news=" + getNews() +
            ", lineups=" + getLineups() +
            "}";
    }

    public Set<FavoriteCharacterDTO> getFavoriteCharacters() {
        return favoriteCharacters;
    }

    public void setFavoriteCharacters(Set<FavoriteCharacterDTO> favoriteCharacters) {
        this.favoriteCharacters = favoriteCharacters;
    }

    public Set<SocialLinkDTO> getSocialLinks() {
        return socialLinks;
    }

    public void setSocialLinks(Set<SocialLinkDTO> socialLinks) {
        this.socialLinks = socialLinks;
    }

    public Integer getNumberOfFollowers() {
        return numberOfFollowers;
    }

    public void setNumberOfFollowers(Integer numberOfFollowers) {
        this.numberOfFollowers = numberOfFollowers;
    }
}
