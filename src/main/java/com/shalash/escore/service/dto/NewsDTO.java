package com.shalash.escore.service.dto;

import com.shalash.escore.domain.enumeration.NewsStatus;
import com.shalash.escore.domain.enumeration.NewsType;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.shalash.escore.domain.News} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class NewsDTO implements Serializable {

    private Long id;

    @NotNull
    private String title;

    @Lob
    private String content;

    private String summary;

    public Boolean getNotify() {
        return notify;
    }

    public void setNotify(Boolean notify) {
        this.notify = notify;
    }

    private Boolean notify;

    @Lob
    private String image;

    @Lob
    private String imageDark;

    private String videoUrl;

    private ZonedDateTime publishDate;

    private String authorName;

    private String authorPicture;

    private String authorProfile;

    private String externalUrl;

    private NewsStatus status;

    private NewsType newsType;

    private Set<GameDTO> games = new HashSet<>();

    private Set<TeamDTO> teams = new HashSet<>();

    private Set<TournamentDTO> tournaments = new HashSet<>();

    private Set<PlayerDTO> players = new HashSet<>();

    private Set<TransferDTO> transfers = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getImageDark() {
        return imageDark;
    }

    public void setImageDark(String imageDark) {
        this.imageDark = imageDark;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public ZonedDateTime getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(ZonedDateTime publishDate) {
        this.publishDate = publishDate;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorPicture() {
        return authorPicture;
    }

    public void setAuthorPicture(String authorPicture) {
        this.authorPicture = authorPicture;
    }

    public String getAuthorProfile() {
        return authorProfile;
    }

    public void setAuthorProfile(String authorProfile) {
        this.authorProfile = authorProfile;
    }

    public String getExternalUrl() {
        return externalUrl;
    }

    public void setExternalUrl(String externalUrl) {
        this.externalUrl = externalUrl;
    }

    public NewsStatus getStatus() {
        return status;
    }

    public void setStatus(NewsStatus status) {
        this.status = status;
    }

    public NewsType getNewsType() {
        return newsType;
    }

    public void setNewsType(NewsType newsType) {
        this.newsType = newsType;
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

    public Set<TournamentDTO> getTournaments() {
        return tournaments;
    }

    public void setTournaments(Set<TournamentDTO> tournaments) {
        this.tournaments = tournaments;
    }

    public Set<PlayerDTO> getPlayers() {
        return players;
    }

    public void setPlayers(Set<PlayerDTO> players) {
        this.players = players;
    }

    public Set<TransferDTO> getTransfers() {
        return transfers;
    }

    public void setTransfers(Set<TransferDTO> transfers) {
        this.transfers = transfers;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NewsDTO)) {
            return false;
        }

        NewsDTO newsDTO = (NewsDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, newsDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "NewsDTO{" +
            "id=" + getId() +
            ", title='" + getTitle() + "'" +
            ", content='" + getContent() + "'" +
            ", summary='" + getSummary() + "'" +
            ", image='" + getImage() + "'" +
            ", imageDark='" + getImageDark() + "'" +
            ", videoUrl='" + getVideoUrl() + "'" +
            ", publishDate='" + getPublishDate() + "'" +
            ", authorName='" + getAuthorName() + "'" +
            ", authorPicture='" + getAuthorPicture() + "'" +
            ", authorProfile='" + getAuthorProfile() + "'" +
            ", externalUrl='" + getExternalUrl() + "'" +
            ", status='" + getStatus() + "'" +
            ", newsType='" + getNewsType() + "'" +
            ", games=" + getGames() +
            ", teams=" + getTeams() +
            ", tournaments=" + getTournaments() +
            ", players=" + getPlayers() +
            ", transfers=" + getTransfers() +
            "}";
    }
}
