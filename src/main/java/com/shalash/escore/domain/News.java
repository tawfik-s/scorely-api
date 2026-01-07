package com.shalash.escore.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.shalash.escore.domain.enumeration.NewsStatus;
import com.shalash.escore.domain.enumeration.NewsType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * A News.
 */
@Entity
@Table(name = "news")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class News implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "title", nullable = false)
    private String title;

    @Lob
    @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "summary")
    private String summary;

    @Lob
    @Column(name = "image")
    private String image;

    @Lob
    @Column(name = "image_dark")
    private String imageDark;

    @Column(name = "video_url")
    private String videoUrl;

    @Column(name = "publish_date")
    private ZonedDateTime publishDate;

    @Column(name = "author_name")
    private String authorName;

    @Column(name = "author_picture")
    private String authorPicture;

    @Column(name = "author_profile")
    private String authorProfile;

    @Column(name = "external_url")
    private String externalUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private NewsStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "news_type")
    private NewsType newsType;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rel_news__game", joinColumns = @JoinColumn(name = "news_id"), inverseJoinColumns = @JoinColumn(name = "game_id"))
    @JsonIgnoreProperties(value = { "teams", "players", "tournaments", "news" }, allowSetters = true)
    private Set<Game> games = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rel_news__team", joinColumns = @JoinColumn(name = "news_id"), inverseJoinColumns = @JoinColumn(name = "team_id"))
    @JsonIgnoreProperties(
        value = { "achievements", "captain", "country", "tournaments", "games", "socialLinks", "matches", "players", "news" },
        allowSetters = true
    )
    private Set<Team> teams = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_news__tournament",
        joinColumns = @JoinColumn(name = "news_id"),
        inverseJoinColumns = @JoinColumn(name = "tournament_id")
    )
    @JsonIgnoreProperties(value = { "country", "games", "socialLinks", "teams", "players", "news" }, allowSetters = true)
    private Set<Tournament> tournaments = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rel_news__player", joinColumns = @JoinColumn(name = "news_id"), inverseJoinColumns = @JoinColumn(name = "player_id"))
    @JsonIgnoreProperties(
        value = { "achievements", "country", "teams", "games", "tournaments", "socialLinks", "favoriteCharacters", "news", "lineups" },
        allowSetters = true
    )
    private Set<Player> players = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_news__transfer",
        joinColumns = @JoinColumn(name = "news_id"),
        inverseJoinColumns = @JoinColumn(name = "transfer_id")
    )
    @JsonIgnoreProperties(value = { "player", "fromTeam", "toTeam", "news" }, allowSetters = true)
    private Set<Transfer> transfers = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public News id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return this.title;
    }

    public News title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return this.content;
    }

    public News content(String content) {
        this.setContent(content);
        return this;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSummary() {
        return this.summary;
    }

    public News summary(String summary) {
        this.setSummary(summary);
        return this;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getImage() {
        return this.image;
    }

    public News image(String image) {
        this.setImage(image);
        return this;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getImageDark() {
        return this.imageDark;
    }

    public News imageDark(String imageDark) {
        this.setImageDark(imageDark);
        return this;
    }

    public void setImageDark(String imageDark) {
        this.imageDark = imageDark;
    }

    public String getVideoUrl() {
        return this.videoUrl;
    }

    public News videoUrl(String videoUrl) {
        this.setVideoUrl(videoUrl);
        return this;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public ZonedDateTime getPublishDate() {
        return this.publishDate;
    }

    public News publishDate(ZonedDateTime publishDate) {
        this.setPublishDate(publishDate);
        return this;
    }

    public void setPublishDate(ZonedDateTime publishDate) {
        this.publishDate = publishDate;
    }

    public String getAuthorName() {
        return this.authorName;
    }

    public News authorName(String authorName) {
        this.setAuthorName(authorName);
        return this;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorPicture() {
        return this.authorPicture;
    }

    public News authorPicture(String authorPicture) {
        this.setAuthorPicture(authorPicture);
        return this;
    }

    public void setAuthorPicture(String authorPicture) {
        this.authorPicture = authorPicture;
    }

    public String getAuthorProfile() {
        return this.authorProfile;
    }

    public News authorProfile(String authorProfile) {
        this.setAuthorProfile(authorProfile);
        return this;
    }

    public void setAuthorProfile(String authorProfile) {
        this.authorProfile = authorProfile;
    }

    public String getExternalUrl() {
        return this.externalUrl;
    }

    public News externalUrl(String externalUrl) {
        this.setExternalUrl(externalUrl);
        return this;
    }

    public void setExternalUrl(String externalUrl) {
        this.externalUrl = externalUrl;
    }

    public NewsStatus getStatus() {
        return this.status;
    }

    public News status(NewsStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(NewsStatus status) {
        this.status = status;
    }

    public NewsType getNewsType() {
        return this.newsType;
    }

    public News newsType(NewsType newsType) {
        this.setNewsType(newsType);
        return this;
    }

    public void setNewsType(NewsType newsType) {
        this.newsType = newsType;
    }

    public Set<Game> getGames() {
        return this.games;
    }

    public void setGames(Set<Game> games) {
        this.games = games;
    }

    public News games(Set<Game> games) {
        this.setGames(games);
        return this;
    }

    public News addGame(Game game) {
        this.games.add(game);
        return this;
    }

    public News removeGame(Game game) {
        this.games.remove(game);
        return this;
    }

    public Set<Team> getTeams() {
        return this.teams;
    }

    public void setTeams(Set<Team> teams) {
        this.teams = teams;
    }

    public News teams(Set<Team> teams) {
        this.setTeams(teams);
        return this;
    }

    public News addTeam(Team team) {
        this.teams.add(team);
        return this;
    }

    public News removeTeam(Team team) {
        this.teams.remove(team);
        return this;
    }

    public Set<Tournament> getTournaments() {
        return this.tournaments;
    }

    public void setTournaments(Set<Tournament> tournaments) {
        this.tournaments = tournaments;
    }

    public News tournaments(Set<Tournament> tournaments) {
        this.setTournaments(tournaments);
        return this;
    }

    public News addTournament(Tournament tournament) {
        this.tournaments.add(tournament);
        return this;
    }

    public News removeTournament(Tournament tournament) {
        this.tournaments.remove(tournament);
        return this;
    }

    public Set<Player> getPlayers() {
        return this.players;
    }

    public void setPlayers(Set<Player> players) {
        this.players = players;
    }

    public News players(Set<Player> players) {
        this.setPlayers(players);
        return this;
    }

    public News addPlayer(Player player) {
        this.players.add(player);
        return this;
    }

    public News removePlayer(Player player) {
        this.players.remove(player);
        return this;
    }

    public Set<Transfer> getTransfers() {
        return this.transfers;
    }

    public void setTransfers(Set<Transfer> transfers) {
        this.transfers = transfers;
    }

    public News transfers(Set<Transfer> transfers) {
        this.setTransfers(transfers);
        return this;
    }

    public News addTransfer(Transfer transfer) {
        this.transfers.add(transfer);
        return this;
    }

    public News removeTransfer(Transfer transfer) {
        this.transfers.remove(transfer);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof News)) {
            return false;
        }
        return getId() != null && getId().equals(((News) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "News{" +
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
            "}";
    }
}
