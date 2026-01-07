package com.shalash.escore.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Lineup} entity. This class is used
 * in {@link com.shalash.escore.web.rest.LineupResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /lineups?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LineupCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LongFilter matchId;

    private LongFilter teamId;

    private LongFilter playerId;

    private Boolean distinct;

    public LineupCriteria() {}

    public LineupCriteria(LineupCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.matchId = other.optionalMatchId().map(LongFilter::copy).orElse(null);
        this.teamId = other.optionalTeamId().map(LongFilter::copy).orElse(null);
        this.playerId = other.optionalPlayerId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public LineupCriteria copy() {
        return new LineupCriteria(this);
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
        final LineupCriteria that = (LineupCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(matchId, that.matchId) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(playerId, that.playerId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, matchId, teamId, playerId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LineupCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalMatchId().map(f -> "matchId=" + f + ", ").orElse("") +
            optionalTeamId().map(f -> "teamId=" + f + ", ").orElse("") +
            optionalPlayerId().map(f -> "playerId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
