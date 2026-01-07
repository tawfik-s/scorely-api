package com.shalash.escore.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.shalash.escore.domain.enumeration.MatchStatus;
import com.shalash.escore.domain.enumeration.MatchType;
import com.shalash.escore.domain.enumeration.VenueType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * A Match.
 */
@Entity
@Table(name = "match")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Match implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "match_date", nullable = false)
    private ZonedDateTime matchDate;

    @NotNull
    @Column(name = "match_time", nullable = false)
    private String matchTime;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MatchStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "match_type", nullable = false)
    private MatchType matchType;

    @Column(name = "series_format")
    private String seriesFormat;

    @Enumerated(EnumType.STRING)
    @Column(name = "venue_type")
    private VenueType venueType;

    @Column(name = "player_1_score")
    private Integer player1Score;

    @Column(name = "player_2_score")
    private Integer player2Score;

    @Lob
    @Column(name = "summary")
    private String summary;

    @Column(name = "venue")
    private String venue;

    @Column(name = "stream_url")
    private String streamUrl;

    @Column(name = "vod_url")
    private String vodUrl;

    @Column(name = "stage")
    private String stage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "country", "games", "socialLinks", "teams", "players", "news" }, allowSetters = true)
    private Tournament tournament;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "achievements", "captain", "country", "tournaments", "games", "socialLinks", "matches", "players", "news" },
        allowSetters = true
    )
    private Team winningTeam;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rel_match__team", joinColumns = @JoinColumn(name = "match_id"), inverseJoinColumns = @JoinColumn(name = "team_id"))
    @JsonIgnoreProperties(
        value = { "achievements", "captain", "country", "tournaments", "games", "socialLinks", "matches", "players", "news" },
        allowSetters = true
    )
    private Set<Team> teams = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Match id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ZonedDateTime getMatchDate() {
        return this.matchDate;
    }

    public Match matchDate(ZonedDateTime matchDate) {
        this.setMatchDate(matchDate);
        return this;
    }

    public void setMatchDate(ZonedDateTime matchDate) {
        this.matchDate = matchDate;
    }

    public String getMatchTime() {
        return this.matchTime;
    }

    public Match matchTime(String matchTime) {
        this.setMatchTime(matchTime);
        return this;
    }

    public void setMatchTime(String matchTime) {
        this.matchTime = matchTime;
    }

    public MatchStatus getStatus() {
        return this.status;
    }

    public Match status(MatchStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }

    public MatchType getMatchType() {
        return this.matchType;
    }

    public Match matchType(MatchType matchType) {
        this.setMatchType(matchType);
        return this;
    }

    public void setMatchType(MatchType matchType) {
        this.matchType = matchType;
    }

    public String getSeriesFormat() {
        return this.seriesFormat;
    }

    public Match seriesFormat(String seriesFormat) {
        this.setSeriesFormat(seriesFormat);
        return this;
    }

    public void setSeriesFormat(String seriesFormat) {
        this.seriesFormat = seriesFormat;
    }

    public VenueType getVenueType() {
        return this.venueType;
    }

    public Match venueType(VenueType venueType) {
        this.setVenueType(venueType);
        return this;
    }

    public void setVenueType(VenueType venueType) {
        this.venueType = venueType;
    }

    public Integer getPlayer1Score() {
        return this.player1Score;
    }

    public Match player1Score(Integer player1Score) {
        this.setPlayer1Score(player1Score);
        return this;
    }

    public void setPlayer1Score(Integer player1Score) {
        this.player1Score = player1Score;
    }

    public Integer getPlayer2Score() {
        return this.player2Score;
    }

    public Match player2Score(Integer player2Score) {
        this.setPlayer2Score(player2Score);
        return this;
    }

    public void setPlayer2Score(Integer player2Score) {
        this.player2Score = player2Score;
    }

    public String getSummary() {
        return this.summary;
    }

    public Match summary(String summary) {
        this.setSummary(summary);
        return this;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getVenue() {
        return this.venue;
    }

    public Match venue(String venue) {
        this.setVenue(venue);
        return this;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getStreamUrl() {
        return this.streamUrl;
    }

    public Match streamUrl(String streamUrl) {
        this.setStreamUrl(streamUrl);
        return this;
    }

    public void setStreamUrl(String streamUrl) {
        this.streamUrl = streamUrl;
    }

    public String getVodUrl() {
        return this.vodUrl;
    }

    public Match vodUrl(String vodUrl) {
        this.setVodUrl(vodUrl);
        return this;
    }

    public void setVodUrl(String vodUrl) {
        this.vodUrl = vodUrl;
    }

    public String getStage() {
        return this.stage;
    }

    public Match stage(String stage) {
        this.setStage(stage);
        return this;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public Tournament getTournament() {
        return this.tournament;
    }

    public void setTournament(Tournament tournament) {
        this.tournament = tournament;
    }

    public Match tournament(Tournament tournament) {
        this.setTournament(tournament);
        return this;
    }

    public Team getWinningTeam() {
        return this.winningTeam;
    }

    public void setWinningTeam(Team team) {
        this.winningTeam = team;
    }

    public Match winningTeam(Team team) {
        this.setWinningTeam(team);
        return this;
    }

    public Set<Team> getTeams() {
        return this.teams;
    }

    public void setTeams(Set<Team> teams) {
        this.teams = teams;
    }

    public Match teams(Set<Team> teams) {
        this.setTeams(teams);
        return this;
    }

    public Match addTeam(Team team) {
        this.teams.add(team);
        return this;
    }

    public Match removeTeam(Team team) {
        this.teams.remove(team);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Match)) {
            return false;
        }
        return getId() != null && getId().equals(((Match) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Match{" +
            "id=" + getId() +
            ", matchDate='" + getMatchDate() + "'" +
            ", matchTime='" + getMatchTime() + "'" +
            ", status='" + getStatus() + "'" +
            ", matchType='" + getMatchType() + "'" +
            ", seriesFormat='" + getSeriesFormat() + "'" +
            ", venueType='" + getVenueType() + "'" +
            ", player1Score=" + getPlayer1Score() +
            ", player2Score=" + getPlayer2Score() +
            ", summary='" + getSummary() + "'" +
            ", venue='" + getVenue() + "'" +
            ", streamUrl='" + getStreamUrl() + "'" +
            ", vodUrl='" + getVodUrl() + "'" +
            ", stage='" + getStage() + "'" +
            "}";
    }
}
