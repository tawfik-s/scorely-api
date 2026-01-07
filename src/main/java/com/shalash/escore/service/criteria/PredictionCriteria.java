package com.shalash.escore.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Prediction} entity. This class is used
 * in {@link com.shalash.escore.web.rest.PredictionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /predictions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PredictionCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private ZonedDateTimeFilter votedAt;

    private LongFilter userId;

    private LongFilter matchId;

    private LongFilter teamId;

    private Boolean distinct;

    public PredictionCriteria() {}

    public PredictionCriteria(PredictionCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.votedAt = other.optionalVotedAt().map(ZonedDateTimeFilter::copy).orElse(null);
        this.userId = other.optionalUserId().map(LongFilter::copy).orElse(null);
        this.matchId = other.optionalMatchId().map(LongFilter::copy).orElse(null);
        this.teamId = other.optionalTeamId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public PredictionCriteria copy() {
        return new PredictionCriteria(this);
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

    public ZonedDateTimeFilter getVotedAt() {
        return votedAt;
    }

    public Optional<ZonedDateTimeFilter> optionalVotedAt() {
        return Optional.ofNullable(votedAt);
    }

    public ZonedDateTimeFilter votedAt() {
        if (votedAt == null) {
            setVotedAt(new ZonedDateTimeFilter());
        }
        return votedAt;
    }

    public void setVotedAt(ZonedDateTimeFilter votedAt) {
        this.votedAt = votedAt;
    }

    public LongFilter getUserId() {
        return userId;
    }

    public Optional<LongFilter> optionalUserId() {
        return Optional.ofNullable(userId);
    }

    public LongFilter userId() {
        if (userId == null) {
            setUserId(new LongFilter());
        }
        return userId;
    }

    public void setUserId(LongFilter userId) {
        this.userId = userId;
    }

    public LongFilter getMatchId() {
        return matchId;
    }

    public Optional<LongFilter> optionalMatchId() {
        return Optional.ofNullable(matchId);
    }

    public LongFilter matchId() {
        if (matchId == null) {
            setMatchId(new LongFilter());
        }
        return matchId;
    }

    public void setMatchId(LongFilter matchId) {
        this.matchId = matchId;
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
        final PredictionCriteria that = (PredictionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(votedAt, that.votedAt) &&
            Objects.equals(userId, that.userId) &&
            Objects.equals(matchId, that.matchId) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, votedAt, userId, matchId, teamId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PredictionCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalVotedAt().map(f -> "votedAt=" + f + ", ").orElse("") +
            optionalUserId().map(f -> "userId=" + f + ", ").orElse("") +
            optionalMatchId().map(f -> "matchId=" + f + ", ").orElse("") +
            optionalTeamId().map(f -> "teamId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
