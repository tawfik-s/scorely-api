package com.shalash.escore.service.dto;

import com.shalash.escore.domain.enumeration.MatchStatus;
import com.shalash.escore.domain.enumeration.MatchType;
import com.shalash.escore.domain.enumeration.VenueType;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.shalash.escore.domain.Match} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MatchDTO implements Serializable {

    private Long id;

    @NotNull
    private ZonedDateTime matchDate;

    @NotNull
    private String matchTime;

    @NotNull
    private MatchStatus status;

    @NotNull
    private MatchType matchType;

    private String seriesFormat;

    private VenueType venueType;

    private Integer player1Score;

    private Integer player2Score;

    @Lob
    private String summary;

    private String venue;

    private String streamUrl;

    private String vodUrl;

    private String stage;

    private TournamentDTO tournament;

    private TeamDTO winningTeam;

    private Set<TeamDTO> teams = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ZonedDateTime getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(ZonedDateTime matchDate) {
        this.matchDate = matchDate;
    }

    public String getMatchTime() {
        return matchTime;
    }

    public void setMatchTime(String matchTime) {
        this.matchTime = matchTime;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }

    public MatchType getMatchType() {
        return matchType;
    }

    public void setMatchType(MatchType matchType) {
        this.matchType = matchType;
    }

    public String getSeriesFormat() {
        return seriesFormat;
    }

    public void setSeriesFormat(String seriesFormat) {
        this.seriesFormat = seriesFormat;
    }

    public VenueType getVenueType() {
        return venueType;
    }

    public void setVenueType(VenueType venueType) {
        this.venueType = venueType;
    }

    public Integer getPlayer1Score() {
        return player1Score;
    }

    public void setPlayer1Score(Integer player1Score) {
        this.player1Score = player1Score;
    }

    public Integer getPlayer2Score() {
        return player2Score;
    }

    public void setPlayer2Score(Integer player2Score) {
        this.player2Score = player2Score;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getStreamUrl() {
        return streamUrl;
    }

    public void setStreamUrl(String streamUrl) {
        this.streamUrl = streamUrl;
    }

    public String getVodUrl() {
        return vodUrl;
    }

    public void setVodUrl(String vodUrl) {
        this.vodUrl = vodUrl;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public TournamentDTO getTournament() {
        return tournament;
    }

    public void setTournament(TournamentDTO tournament) {
        this.tournament = tournament;
    }

    public TeamDTO getWinningTeam() {
        return winningTeam;
    }

    public void setWinningTeam(TeamDTO winningTeam) {
        this.winningTeam = winningTeam;
    }

    public Set<TeamDTO> getTeams() {
        return teams;
    }

    public void setTeams(Set<TeamDTO> teams) {
        this.teams = teams;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MatchDTO)) {
            return false;
        }

        MatchDTO matchDTO = (MatchDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, matchDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MatchDTO{" +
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
            ", tournament=" + getTournament() +
            ", winningTeam=" + getWinningTeam() +
            ", teams=" + getTeams() +
            "}";
    }
}
