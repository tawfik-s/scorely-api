package com.shalash.escore.service.dto;

import com.shalash.escore.domain.enumeration.TournamentStatus;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import lombok.Data;

/**
 * A DTO for the {@link com.shalash.escore.domain.Tournament} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TournamentDTO implements Serializable {

    private Long id;

    @NotNull
    private String name;

    private String organizer;

    public Boolean getSubscribed() {
        return subscribed;
    }

    public void setSubscribed(Boolean subscribed) {
        this.subscribed = subscribed;
    }

    private Boolean subscribed;

    private ZonedDateTime startDate;

    @Lob
    private String description;

    private ZonedDateTime endDate;

    private String venue;

    private BigDecimal prizePool;

    private TournamentStatus status;

    @Lob
    private String socialLink;

    private String logo;

    private String logoDark;

    @NotNull
    private Integer winningPoints;

    @NotNull
    private Integer losingPoints;

    @NotNull
    private Integer drawPoints;

    private CountryDTO country;

    private Set<GameDTO> games = new HashSet<>();

    private Set<TeamDTO> teams = new HashSet<>();

    private Set<PlayerDTO> players = new HashSet<>();

    private Set<NewsDTO> news = new HashSet<>();

    private Set<SocialLinkDTO> socialLinks = new HashSet<>();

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

    public String getOrganizer() {
        return organizer;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    public ZonedDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(ZonedDateTime startDate) {
        this.startDate = startDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ZonedDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(ZonedDateTime endDate) {
        this.endDate = endDate;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public BigDecimal getPrizePool() {
        return prizePool;
    }

    public void setPrizePool(BigDecimal prizePool) {
        this.prizePool = prizePool;
    }

    public TournamentStatus getStatus() {
        return status;
    }

    public void setStatus(TournamentStatus status) {
        this.status = status;
    }

    public String getSocialLink() {
        return socialLink;
    }

    public void setSocialLink(String socialLink) {
        this.socialLink = socialLink;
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

    public Integer getWinningPoints() {
        return winningPoints;
    }

    public void setWinningPoints(Integer winningPoints) {
        this.winningPoints = winningPoints;
    }

    public Integer getLosingPoints() {
        return losingPoints;
    }

    public void setLosingPoints(Integer losingPoints) {
        this.losingPoints = losingPoints;
    }

    public Integer getDrawPoints() {
        return drawPoints;
    }

    public void setDrawPoints(Integer drawPoints) {
        this.drawPoints = drawPoints;
    }

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    public Set<GameDTO> getGames() {
        return games;
    }

    public void setGames(Set<GameDTO> games) {
        this.games = games;
    }

    public Set<TeamDTO> getTeams() {
        return teams;
    }

    public void setTeams(Set<TeamDTO> teams) {
        this.teams = teams;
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
        if (!(o instanceof TournamentDTO)) {
            return false;
        }

        TournamentDTO tournamentDTO = (TournamentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tournamentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TournamentDTO{" +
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
            ", country=" + getCountry() +
            ", games=" + getGames() +
            ", teams=" + getTeams() +
            ", players=" + getPlayers() +
            ", news=" + getNews() +
            "}";
    }

    public Set<SocialLinkDTO> getSocialLinks() {
        return socialLinks;
    }

    public void setSocialLinks(Set<SocialLinkDTO> socialLinks) {
        this.socialLinks = socialLinks;
    }
}
