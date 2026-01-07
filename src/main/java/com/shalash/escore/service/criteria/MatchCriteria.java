package com.shalash.escore.service.criteria;

import com.shalash.escore.domain.enumeration.MatchStatus;
import com.shalash.escore.domain.enumeration.MatchType;
import com.shalash.escore.domain.enumeration.VenueType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Match} entity. This class is used
 * in {@link com.shalash.escore.web.rest.MatchResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /matches?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MatchCriteria implements Serializable, Criteria {

    /**
     * Class for filtering MatchStatus
     */
    public static class MatchStatusFilter extends Filter<MatchStatus> {

        public MatchStatusFilter() {}

        public MatchStatusFilter(MatchStatusFilter filter) {
            super(filter);
        }

        @Override
        public MatchStatusFilter copy() {
            return new MatchStatusFilter(this);
        }
    }

    /**
     * Class for filtering MatchType
     */
    public static class MatchTypeFilter extends Filter<MatchType> {

        public MatchTypeFilter() {}

        public MatchTypeFilter(MatchTypeFilter filter) {
            super(filter);
        }

        @Override
        public MatchTypeFilter copy() {
            return new MatchTypeFilter(this);
        }
    }

    /**
     * Class for filtering VenueType
     */
    public static class VenueTypeFilter extends Filter<VenueType> {

        public VenueTypeFilter() {}

        public VenueTypeFilter(VenueTypeFilter filter) {
            super(filter);
        }

        @Override
        public VenueTypeFilter copy() {
            return new VenueTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private ZonedDateTimeFilter matchDate;

    private StringFilter matchTime;

    private MatchStatusFilter status;

    private MatchTypeFilter matchType;

    private StringFilter seriesFormat;

    private VenueTypeFilter venueType;

    private IntegerFilter player1Score;

    private IntegerFilter player2Score;

    private StringFilter venue;

    private StringFilter streamUrl;

    private StringFilter vodUrl;

    private StringFilter stage;

    private LongFilter tournamentId;

    private LongFilter winningTeamId;

    private LongFilter teamId;

    private Boolean distinct;

    public MatchCriteria() {}

    public MatchCriteria(MatchCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.matchDate = other.optionalMatchDate().map(ZonedDateTimeFilter::copy).orElse(null);
        this.matchTime = other.optionalMatchTime().map(StringFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(MatchStatusFilter::copy).orElse(null);
        this.matchType = other.optionalMatchType().map(MatchTypeFilter::copy).orElse(null);
        this.seriesFormat = other.optionalSeriesFormat().map(StringFilter::copy).orElse(null);
        this.venueType = other.optionalVenueType().map(VenueTypeFilter::copy).orElse(null);
        this.player1Score = other.optionalPlayer1Score().map(IntegerFilter::copy).orElse(null);
        this.player2Score = other.optionalPlayer2Score().map(IntegerFilter::copy).orElse(null);
        this.venue = other.optionalVenue().map(StringFilter::copy).orElse(null);
        this.streamUrl = other.optionalStreamUrl().map(StringFilter::copy).orElse(null);
        this.vodUrl = other.optionalVodUrl().map(StringFilter::copy).orElse(null);
        this.stage = other.optionalStage().map(StringFilter::copy).orElse(null);
        this.tournamentId = other.optionalTournamentId().map(LongFilter::copy).orElse(null);
        this.winningTeamId = other.optionalWinningTeamId().map(LongFilter::copy).orElse(null);
        this.teamId = other.optionalTeamId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public MatchCriteria copy() {
        return new MatchCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public ZonedDateTimeFilter getMatchDate() {
        return matchDate;
    }

    public Optional<ZonedDateTimeFilter> optionalMatchDate() {
        return Optional.ofNullable(matchDate);
    }

    public ZonedDateTimeFilter matchDate() {
        if (matchDate == null) {
            setMatchDate(new ZonedDateTimeFilter());
        }
        return matchDate;
    }

    public void setMatchDate(ZonedDateTimeFilter matchDate) {
        this.matchDate = matchDate;
    }

    public StringFilter getMatchTime() {
        return matchTime;
    }

    public Optional<StringFilter> optionalMatchTime() {
        return Optional.ofNullable(matchTime);
    }

    public StringFilter matchTime() {
        if (matchTime == null) {
            setMatchTime(new StringFilter());
        }
        return matchTime;
    }

    public void setMatchTime(StringFilter matchTime) {
        this.matchTime = matchTime;
    }

    public MatchStatusFilter getStatus() {
        return status;
    }

    public Optional<MatchStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public MatchStatusFilter status() {
        if (status == null) {
            setStatus(new MatchStatusFilter());
        }
        return status;
    }

    public void setStatus(MatchStatusFilter status) {
        this.status = status;
    }

    public MatchTypeFilter getMatchType() {
        return matchType;
    }

    public Optional<MatchTypeFilter> optionalMatchType() {
        return Optional.ofNullable(matchType);
    }

    public MatchTypeFilter matchType() {
        if (matchType == null) {
            setMatchType(new MatchTypeFilter());
        }
        return matchType;
    }

    public void setMatchType(MatchTypeFilter matchType) {
        this.matchType = matchType;
    }

    public StringFilter getSeriesFormat() {
        return seriesFormat;
    }

    public Optional<StringFilter> optionalSeriesFormat() {
        return Optional.ofNullable(seriesFormat);
    }

    public StringFilter seriesFormat() {
        if (seriesFormat == null) {
            setSeriesFormat(new StringFilter());
        }
        return seriesFormat;
    }

    public void setSeriesFormat(StringFilter seriesFormat) {
        this.seriesFormat = seriesFormat;
    }

    public VenueTypeFilter getVenueType() {
        return venueType;
    }

    public Optional<VenueTypeFilter> optionalVenueType() {
        return Optional.ofNullable(venueType);
    }

    public VenueTypeFilter venueType() {
        if (venueType == null) {
            setVenueType(new VenueTypeFilter());
        }
        return venueType;
    }

    public void setVenueType(VenueTypeFilter venueType) {
        this.venueType = venueType;
    }

    public IntegerFilter getPlayer1Score() {
        return player1Score;
    }

    public Optional<IntegerFilter> optionalPlayer1Score() {
        return Optional.ofNullable(player1Score);
    }

    public IntegerFilter player1Score() {
        if (player1Score == null) {
            setPlayer1Score(new IntegerFilter());
        }
        return player1Score;
    }

    public void setPlayer1Score(IntegerFilter player1Score) {
        this.player1Score = player1Score;
    }

    public IntegerFilter getPlayer2Score() {
        return player2Score;
    }

    public Optional<IntegerFilter> optionalPlayer2Score() {
        return Optional.ofNullable(player2Score);
    }

    public IntegerFilter player2Score() {
        if (player2Score == null) {
            setPlayer2Score(new IntegerFilter());
        }
        return player2Score;
    }

    public void setPlayer2Score(IntegerFilter player2Score) {
        this.player2Score = player2Score;
    }

    public StringFilter getVenue() {
        return venue;
    }

    public Optional<StringFilter> optionalVenue() {
        return Optional.ofNullable(venue);
    }

    public StringFilter venue() {
        if (venue == null) {
            setVenue(new StringFilter());
        }
        return venue;
    }

    public void setVenue(StringFilter venue) {
        this.venue = venue;
    }

    public StringFilter getStreamUrl() {
        return streamUrl;
    }

    public Optional<StringFilter> optionalStreamUrl() {
        return Optional.ofNullable(streamUrl);
    }

    public StringFilter streamUrl() {
        if (streamUrl == null) {
            setStreamUrl(new StringFilter());
        }
        return streamUrl;
    }

    public void setStreamUrl(StringFilter streamUrl) {
        this.streamUrl = streamUrl;
    }

    public StringFilter getVodUrl() {
        return vodUrl;
    }

    public Optional<StringFilter> optionalVodUrl() {
        return Optional.ofNullable(vodUrl);
    }

    public StringFilter vodUrl() {
        if (vodUrl == null) {
            setVodUrl(new StringFilter());
        }
        return vodUrl;
    }

    public void setVodUrl(StringFilter vodUrl) {
        this.vodUrl = vodUrl;
    }

    public StringFilter getStage() {
        return stage;
    }

    public Optional<StringFilter> optionalStage() {
        return Optional.ofNullable(stage);
    }

    public StringFilter stage() {
        if (stage == null) {
            setStage(new StringFilter());
        }
        return stage;
    }

    public void setStage(StringFilter stage) {
        this.stage = stage;
    }

    public LongFilter getTournamentId() {
        return tournamentId;
    }

    public Optional<LongFilter> optionalTournamentId() {
        return Optional.ofNullable(tournamentId);
    }

    public LongFilter tournamentId() {
        if (tournamentId == null) {
            setTournamentId(new LongFilter());
        }
        return tournamentId;
    }

    public void setTournamentId(LongFilter tournamentId) {
        this.tournamentId = tournamentId;
    }

    public LongFilter getWinningTeamId() {
        return winningTeamId;
    }

    public Optional<LongFilter> optionalWinningTeamId() {
        return Optional.ofNullable(winningTeamId);
    }

    public LongFilter winningTeamId() {
        if (winningTeamId == null) {
            setWinningTeamId(new LongFilter());
        }
        return winningTeamId;
    }

    public void setWinningTeamId(LongFilter winningTeamId) {
        this.winningTeamId = winningTeamId;
    }

    public LongFilter getTeamId() {
        return teamId;
    }

    public Optional<LongFilter> optionalTeamId() {
        return Optional.ofNullable(teamId);
    }

    public LongFilter teamId() {
        if (teamId == null) {
            setTeamId(new LongFilter());
        }
        return teamId;
    }

    public void setTeamId(LongFilter teamId) {
        this.teamId = teamId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final MatchCriteria that = (MatchCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(matchDate, that.matchDate) &&
            Objects.equals(matchTime, that.matchTime) &&
            Objects.equals(status, that.status) &&
            Objects.equals(matchType, that.matchType) &&
            Objects.equals(seriesFormat, that.seriesFormat) &&
            Objects.equals(venueType, that.venueType) &&
            Objects.equals(player1Score, that.player1Score) &&
            Objects.equals(player2Score, that.player2Score) &&
            Objects.equals(venue, that.venue) &&
            Objects.equals(streamUrl, that.streamUrl) &&
            Objects.equals(vodUrl, that.vodUrl) &&
            Objects.equals(stage, that.stage) &&
            Objects.equals(tournamentId, that.tournamentId) &&
            Objects.equals(winningTeamId, that.winningTeamId) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            matchDate,
            matchTime,
            status,
            matchType,
            seriesFormat,
            venueType,
            player1Score,
            player2Score,
            venue,
            streamUrl,
            vodUrl,
            stage,
            tournamentId,
            winningTeamId,
            teamId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MatchCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalMatchDate().map(f -> "matchDate=" + f + ", ").orElse("") +
            optionalMatchTime().map(f -> "matchTime=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalMatchType().map(f -> "matchType=" + f + ", ").orElse("") +
            optionalSeriesFormat().map(f -> "seriesFormat=" + f + ", ").orElse("") +
            optionalVenueType().map(f -> "venueType=" + f + ", ").orElse("") +
            optionalPlayer1Score().map(f -> "player1Score=" + f + ", ").orElse("") +
            optionalPlayer2Score().map(f -> "player2Score=" + f + ", ").orElse("") +
            optionalVenue().map(f -> "venue=" + f + ", ").orElse("") +
            optionalStreamUrl().map(f -> "streamUrl=" + f + ", ").orElse("") +
            optionalVodUrl().map(f -> "vodUrl=" + f + ", ").orElse("") +
            optionalStage().map(f -> "stage=" + f + ", ").orElse("") +
            optionalTournamentId().map(f -> "tournamentId=" + f + ", ").orElse("") +
            optionalWinningTeamId().map(f -> "winningTeamId=" + f + ", ").orElse("") +
            optionalTeamId().map(f -> "teamId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
