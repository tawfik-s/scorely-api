package com.shalash.escore.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Standing} entity. This class is used
 * in {@link com.shalash.escore.web.rest.StandingResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /standings?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class StandingCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private IntegerFilter wins;

    private IntegerFilter losses;

    private IntegerFilter draws;

    private IntegerFilter points;

    private IntegerFilter position;

    private LongFilter teamId;

    private LongFilter tournamentId;

    private Boolean distinct;

    public StandingCriteria() {}

    public StandingCriteria(StandingCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.wins = other.optionalWins().map(IntegerFilter::copy).orElse(null);
        this.losses = other.optionalLosses().map(IntegerFilter::copy).orElse(null);
        this.draws = other.optionalDraws().map(IntegerFilter::copy).orElse(null);
        this.points = other.optionalPoints().map(IntegerFilter::copy).orElse(null);
        this.position = other.optionalPosition().map(IntegerFilter::copy).orElse(null);
        this.teamId = other.optionalTeamId().map(LongFilter::copy).orElse(null);
        this.tournamentId = other.optionalTournamentId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public StandingCriteria copy() {
        return new StandingCriteria(this);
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

    public IntegerFilter getWins() {
        return wins;
    }

    public Optional<IntegerFilter> optionalWins() {
        return Optional.ofNullable(wins);
    }

    public IntegerFilter wins() {
        if (wins == null) {
            setWins(new IntegerFilter());
        }
        return wins;
    }

    public void setWins(IntegerFilter wins) {
        this.wins = wins;
    }

    public IntegerFilter getLosses() {
        return losses;
    }

    public Optional<IntegerFilter> optionalLosses() {
        return Optional.ofNullable(losses);
    }

    public IntegerFilter losses() {
        if (losses == null) {
            setLosses(new IntegerFilter());
        }
        return losses;
    }

    public void setLosses(IntegerFilter losses) {
        this.losses = losses;
    }

    public IntegerFilter getDraws() {
        return draws;
    }

    public Optional<IntegerFilter> optionalDraws() {
        return Optional.ofNullable(draws);
    }

    public IntegerFilter draws() {
        if (draws == null) {
            setDraws(new IntegerFilter());
        }
        return draws;
    }

    public void setDraws(IntegerFilter draws) {
        this.draws = draws;
    }

    public IntegerFilter getPoints() {
        return points;
    }

    public Optional<IntegerFilter> optionalPoints() {
        return Optional.ofNullable(points);
    }

    public IntegerFilter points() {
        if (points == null) {
            setPoints(new IntegerFilter());
        }
        return points;
    }

    public void setPoints(IntegerFilter points) {
        this.points = points;
    }

    public IntegerFilter getPosition() {
        return position;
    }

    public Optional<IntegerFilter> optionalPosition() {
        return Optional.ofNullable(position);
    }

    public IntegerFilter position() {
        if (position == null) {
            setPosition(new IntegerFilter());
        }
        return position;
    }

    public void setPosition(IntegerFilter position) {
        this.position = position;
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
        final StandingCriteria that = (StandingCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(wins, that.wins) &&
            Objects.equals(losses, that.losses) &&
            Objects.equals(draws, that.draws) &&
            Objects.equals(points, that.points) &&
            Objects.equals(position, that.position) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(tournamentId, that.tournamentId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, wins, losses, draws, points, position, teamId, tournamentId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "StandingCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalWins().map(f -> "wins=" + f + ", ").orElse("") +
            optionalLosses().map(f -> "losses=" + f + ", ").orElse("") +
            optionalDraws().map(f -> "draws=" + f + ", ").orElse("") +
            optionalPoints().map(f -> "points=" + f + ", ").orElse("") +
            optionalPosition().map(f -> "position=" + f + ", ").orElse("") +
            optionalTeamId().map(f -> "teamId=" + f + ", ").orElse("") +
            optionalTournamentId().map(f -> "tournamentId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
