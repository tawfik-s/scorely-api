package com.shalash.escore.service.criteria;

import com.shalash.escore.domain.enumeration.TournamentStatus;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Tournament} entity. This class is used
 * in {@link com.shalash.escore.web.rest.TournamentResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /tournaments?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TournamentCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TournamentStatus
     */
    public static class TournamentStatusFilter extends Filter<TournamentStatus> {

        public TournamentStatusFilter() {}

        public TournamentStatusFilter(TournamentStatusFilter filter) {
            super(filter);
        }

        @Override
        public TournamentStatusFilter copy() {
            return new TournamentStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter name;

    private StringFilter organizer;

    private ZonedDateTimeFilter startDate;

    private ZonedDateTimeFilter endDate;

    private StringFilter venue;

    private BigDecimalFilter prizePool;

    private TournamentStatusFilter status;

    private StringFilter logo;

    private StringFilter logoDark;

    private IntegerFilter winningPoints;

    private IntegerFilter losingPoints;

    private IntegerFilter drawPoints;

    private LongFilter countryId;

    private LongFilter gameId;

    private LongFilter socialLinksId;

    private LongFilter teamId;

    private LongFilter playerId;

    private LongFilter newsId;

    private Boolean distinct;

    public TournamentCriteria() {}

    public TournamentCriteria(TournamentCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.name = other.optionalName().map(StringFilter::copy).orElse(null);
        this.organizer = other.optionalOrganizer().map(StringFilter::copy).orElse(null);
        this.startDate = other.optionalStartDate().map(ZonedDateTimeFilter::copy).orElse(null);
        this.endDate = other.optionalEndDate().map(ZonedDateTimeFilter::copy).orElse(null);
        this.venue = other.optionalVenue().map(StringFilter::copy).orElse(null);
        this.prizePool = other.optionalPrizePool().map(BigDecimalFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(TournamentStatusFilter::copy).orElse(null);
        this.logo = other.optionalLogo().map(StringFilter::copy).orElse(null);
        this.logoDark = other.optionalLogoDark().map(StringFilter::copy).orElse(null);
        this.winningPoints = other.optionalWinningPoints().map(IntegerFilter::copy).orElse(null);
        this.losingPoints = other.optionalLosingPoints().map(IntegerFilter::copy).orElse(null);
        this.drawPoints = other.optionalDrawPoints().map(IntegerFilter::copy).orElse(null);
        this.countryId = other.optionalCountryId().map(LongFilter::copy).orElse(null);
        this.gameId = other.optionalGameId().map(LongFilter::copy).orElse(null);
        this.socialLinksId = other.optionalSocialLinksId().map(LongFilter::copy).orElse(null);
        this.teamId = other.optionalTeamId().map(LongFilter::copy).orElse(null);
        this.playerId = other.optionalPlayerId().map(LongFilter::copy).orElse(null);
        this.newsId = other.optionalNewsId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public TournamentCriteria copy() {
        return new TournamentCriteria(this);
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

    public StringFilter getName() {
        return name;
    }

    public Optional<StringFilter> optionalName() {
        return Optional.ofNullable(name);
    }

    public StringFilter name() {
        if (name == null) {
            setName(new StringFilter());
        }
        return name;
    }

    public void setName(StringFilter name) {
        this.name = name;
    }

    public StringFilter getOrganizer() {
        return organizer;
    }

    public Optional<StringFilter> optionalOrganizer() {
        return Optional.ofNullable(organizer);
    }

    public StringFilter organizer() {
        if (organizer == null) {
            setOrganizer(new StringFilter());
        }
        return organizer;
    }

    public void setOrganizer(StringFilter organizer) {
        this.organizer = organizer;
    }

    public ZonedDateTimeFilter getStartDate() {
        return startDate;
    }

    public Optional<ZonedDateTimeFilter> optionalStartDate() {
        return Optional.ofNullable(startDate);
    }

    public ZonedDateTimeFilter startDate() {
        if (startDate == null) {
            setStartDate(new ZonedDateTimeFilter());
        }
        return startDate;
    }

    public void setStartDate(ZonedDateTimeFilter startDate) {
        this.startDate = startDate;
    }

    public ZonedDateTimeFilter getEndDate() {
        return endDate;
    }

    public Optional<ZonedDateTimeFilter> optionalEndDate() {
        return Optional.ofNullable(endDate);
    }

    public ZonedDateTimeFilter endDate() {
        if (endDate == null) {
            setEndDate(new ZonedDateTimeFilter());
        }
        return endDate;
    }

    public void setEndDate(ZonedDateTimeFilter endDate) {
        this.endDate = endDate;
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

    public BigDecimalFilter getPrizePool() {
        return prizePool;
    }

    public Optional<BigDecimalFilter> optionalPrizePool() {
        return Optional.ofNullable(prizePool);
    }

    public BigDecimalFilter prizePool() {
        if (prizePool == null) {
            setPrizePool(new BigDecimalFilter());
        }
        return prizePool;
    }

    public void setPrizePool(BigDecimalFilter prizePool) {
        this.prizePool = prizePool;
    }

    public TournamentStatusFilter getStatus() {
        return status;
    }

    public Optional<TournamentStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public TournamentStatusFilter status() {
        if (status == null) {
            setStatus(new TournamentStatusFilter());
        }
        return status;
    }

    public void setStatus(TournamentStatusFilter status) {
        this.status = status;
    }

    public StringFilter getLogo() {
        return logo;
    }

    public Optional<StringFilter> optionalLogo() {
        return Optional.ofNullable(logo);
    }

    public StringFilter logo() {
        if (logo == null) {
            setLogo(new StringFilter());
        }
        return logo;
    }

    public void setLogo(StringFilter logo) {
        this.logo = logo;
    }

    public StringFilter getLogoDark() {
        return logoDark;
    }

    public Optional<StringFilter> optionalLogoDark() {
        return Optional.ofNullable(logoDark);
    }

    public StringFilter logoDark() {
        if (logoDark == null) {
            setLogoDark(new StringFilter());
        }
        return logoDark;
    }

    public void setLogoDark(StringFilter logoDark) {
        this.logoDark = logoDark;
    }

    public IntegerFilter getWinningPoints() {
        return winningPoints;
    }

    public Optional<IntegerFilter> optionalWinningPoints() {
        return Optional.ofNullable(winningPoints);
    }

    public IntegerFilter winningPoints() {
        if (winningPoints == null) {
            setWinningPoints(new IntegerFilter());
        }
        return winningPoints;
    }

    public void setWinningPoints(IntegerFilter winningPoints) {
        this.winningPoints = winningPoints;
    }

    public IntegerFilter getLosingPoints() {
        return losingPoints;
    }

    public Optional<IntegerFilter> optionalLosingPoints() {
        return Optional.ofNullable(losingPoints);
    }

    public IntegerFilter losingPoints() {
        if (losingPoints == null) {
            setLosingPoints(new IntegerFilter());
        }
        return losingPoints;
    }

    public void setLosingPoints(IntegerFilter losingPoints) {
        this.losingPoints = losingPoints;
    }

    public IntegerFilter getDrawPoints() {
        return drawPoints;
    }

    public Optional<IntegerFilter> optionalDrawPoints() {
        return Optional.ofNullable(drawPoints);
    }

    public IntegerFilter drawPoints() {
        if (drawPoints == null) {
            setDrawPoints(new IntegerFilter());
        }
        return drawPoints;
    }

    public void setDrawPoints(IntegerFilter drawPoints) {
        this.drawPoints = drawPoints;
    }

    public LongFilter getCountryId() {
        return countryId;
    }

    public Optional<LongFilter> optionalCountryId() {
        return Optional.ofNullable(countryId);
    }

    public LongFilter countryId() {
        if (countryId == null) {
            setCountryId(new LongFilter());
        }
        return countryId;
    }

    public void setCountryId(LongFilter countryId) {
        this.countryId = countryId;
    }

    public LongFilter getGameId() {
        return gameId;
    }

    public Optional<LongFilter> optionalGameId() {
        return Optional.ofNullable(gameId);
    }

    public LongFilter gameId() {
        if (gameId == null) {
            setGameId(new LongFilter());
        }
        return gameId;
    }

    public void setGameId(LongFilter gameId) {
        this.gameId = gameId;
    }

    public LongFilter getSocialLinksId() {
        return socialLinksId;
    }

    public Optional<LongFilter> optionalSocialLinksId() {
        return Optional.ofNullable(socialLinksId);
    }

    public LongFilter socialLinksId() {
        if (socialLinksId == null) {
            setSocialLinksId(new LongFilter());
        }
        return socialLinksId;
    }

    public void setSocialLinksId(LongFilter socialLinksId) {
        this.socialLinksId = socialLinksId;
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

    public LongFilter getPlayerId() {
        return playerId;
    }

    public Optional<LongFilter> optionalPlayerId() {
        return Optional.ofNullable(playerId);
    }

    public LongFilter playerId() {
        if (playerId == null) {
            setPlayerId(new LongFilter());
        }
        return playerId;
    }

    public void setPlayerId(LongFilter playerId) {
        this.playerId = playerId;
    }

    public LongFilter getNewsId() {
        return newsId;
    }

    public Optional<LongFilter> optionalNewsId() {
        return Optional.ofNullable(newsId);
    }

    public LongFilter newsId() {
        if (newsId == null) {
            setNewsId(new LongFilter());
        }
        return newsId;
    }

    public void setNewsId(LongFilter newsId) {
        this.newsId = newsId;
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
        final TournamentCriteria that = (TournamentCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(name, that.name) &&
            Objects.equals(organizer, that.organizer) &&
            Objects.equals(startDate, that.startDate) &&
            Objects.equals(endDate, that.endDate) &&
            Objects.equals(venue, that.venue) &&
            Objects.equals(prizePool, that.prizePool) &&
            Objects.equals(status, that.status) &&
            Objects.equals(logo, that.logo) &&
            Objects.equals(logoDark, that.logoDark) &&
            Objects.equals(winningPoints, that.winningPoints) &&
            Objects.equals(losingPoints, that.losingPoints) &&
            Objects.equals(drawPoints, that.drawPoints) &&
            Objects.equals(countryId, that.countryId) &&
            Objects.equals(gameId, that.gameId) &&
            Objects.equals(socialLinksId, that.socialLinksId) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(playerId, that.playerId) &&
            Objects.equals(newsId, that.newsId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            name,
            organizer,
            startDate,
            endDate,
            venue,
            prizePool,
            status,
            logo,
            logoDark,
            winningPoints,
            losingPoints,
            drawPoints,
            countryId,
            gameId,
            socialLinksId,
            teamId,
            playerId,
            newsId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TournamentCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalName().map(f -> "name=" + f + ", ").orElse("") +
            optionalOrganizer().map(f -> "organizer=" + f + ", ").orElse("") +
            optionalStartDate().map(f -> "startDate=" + f + ", ").orElse("") +
            optionalEndDate().map(f -> "endDate=" + f + ", ").orElse("") +
            optionalVenue().map(f -> "venue=" + f + ", ").orElse("") +
            optionalPrizePool().map(f -> "prizePool=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalLogo().map(f -> "logo=" + f + ", ").orElse("") +
            optionalLogoDark().map(f -> "logoDark=" + f + ", ").orElse("") +
            optionalWinningPoints().map(f -> "winningPoints=" + f + ", ").orElse("") +
            optionalLosingPoints().map(f -> "losingPoints=" + f + ", ").orElse("") +
            optionalDrawPoints().map(f -> "drawPoints=" + f + ", ").orElse("") +
            optionalCountryId().map(f -> "countryId=" + f + ", ").orElse("") +
            optionalGameId().map(f -> "gameId=" + f + ", ").orElse("") +
            optionalSocialLinksId().map(f -> "socialLinksId=" + f + ", ").orElse("") +
            optionalTeamId().map(f -> "teamId=" + f + ", ").orElse("") +
            optionalPlayerId().map(f -> "playerId=" + f + ", ").orElse("") +
            optionalNewsId().map(f -> "newsId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
