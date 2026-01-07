package com.shalash.escore.service.criteria;

import com.shalash.escore.domain.enumeration.BracketType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Bracket} entity. This class is used
 * in {@link com.shalash.escore.web.rest.BracketResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /brackets?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BracketCriteria implements Serializable, Criteria {

    /**
     * Class for filtering BracketType
     */
    public static class BracketTypeFilter extends Filter<BracketType> {

        public BracketTypeFilter() {}

        public BracketTypeFilter(BracketTypeFilter filter) {
            super(filter);
        }

        @Override
        public BracketTypeFilter copy() {
            return new BracketTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private BracketTypeFilter bracketType;

    private LongFilter tournamentId;

    private Boolean distinct;

    public BracketCriteria() {}

    public BracketCriteria(BracketCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.bracketType = other.optionalBracketType().map(BracketTypeFilter::copy).orElse(null);
        this.tournamentId = other.optionalTournamentId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public BracketCriteria copy() {
        return new BracketCriteria(this);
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

    public BracketTypeFilter getBracketType() {
        return bracketType;
    }

    public Optional<BracketTypeFilter> optionalBracketType() {
        return Optional.ofNullable(bracketType);
    }

    public BracketTypeFilter bracketType() {
        if (bracketType == null) {
            setBracketType(new BracketTypeFilter());
        }
        return bracketType;
    }

    public void setBracketType(BracketTypeFilter bracketType) {
        this.bracketType = bracketType;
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
        final BracketCriteria that = (BracketCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(bracketType, that.bracketType) &&
            Objects.equals(tournamentId, that.tournamentId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, bracketType, tournamentId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BracketCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalBracketType().map(f -> "bracketType=" + f + ", ").orElse("") +
            optionalTournamentId().map(f -> "tournamentId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
