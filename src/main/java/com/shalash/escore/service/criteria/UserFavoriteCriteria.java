package com.shalash.escore.service.criteria;

import com.shalash.escore.domain.enumeration.FavoriteType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.UserFavorite} entity. This class is used
 * in {@link com.shalash.escore.web.rest.UserFavoriteResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /user-favorites?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserFavoriteCriteria implements Serializable, Criteria {

    /**
     * Class for filtering FavoriteType
     */
    public static class FavoriteTypeFilter extends Filter<FavoriteType> {

        public FavoriteTypeFilter() {}

        public FavoriteTypeFilter(FavoriteTypeFilter filter) {
            super(filter);
        }

        @Override
        public FavoriteTypeFilter copy() {
            return new FavoriteTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private FavoriteTypeFilter favoriteType;

    private LongFilter entityId;

    private StringFilter entityType;

    private ZonedDateTimeFilter addedAt;

    private LongFilter userId;

    private LongFilter teamId;

    private LongFilter playerId;

    private LongFilter gameId;

    private LongFilter tournamentId;

    private Boolean distinct;

    public UserFavoriteCriteria() {}

    public UserFavoriteCriteria(UserFavoriteCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.favoriteType = other.optionalFavoriteType().map(FavoriteTypeFilter::copy).orElse(null);
        this.entityId = other.optionalEntityId().map(LongFilter::copy).orElse(null);
        this.entityType = other.optionalEntityType().map(StringFilter::copy).orElse(null);
        this.addedAt = other.optionalAddedAt().map(ZonedDateTimeFilter::copy).orElse(null);
        this.userId = other.optionalUserId().map(LongFilter::copy).orElse(null);
        this.teamId = other.optionalTeamId().map(LongFilter::copy).orElse(null);
        this.playerId = other.optionalPlayerId().map(LongFilter::copy).orElse(null);
        this.gameId = other.optionalGameId().map(LongFilter::copy).orElse(null);
        this.tournamentId = other.optionalTournamentId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public UserFavoriteCriteria copy() {
        return new UserFavoriteCriteria(this);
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

    public FavoriteTypeFilter getFavoriteType() {
        return favoriteType;
    }

    public Optional<FavoriteTypeFilter> optionalFavoriteType() {
        return Optional.ofNullable(favoriteType);
    }

    public FavoriteTypeFilter favoriteType() {
        if (favoriteType == null) {
            setFavoriteType(new FavoriteTypeFilter());
        }
        return favoriteType;
    }

    public void setFavoriteType(FavoriteTypeFilter favoriteType) {
        this.favoriteType = favoriteType;
    }

    public LongFilter getEntityId() {
        return entityId;
    }

    public Optional<LongFilter> optionalEntityId() {
        return Optional.ofNullable(entityId);
    }

    public LongFilter entityId() {
        if (entityId == null) {
            setEntityId(new LongFilter());
        }
        return entityId;
    }

    public void setEntityId(LongFilter entityId) {
        this.entityId = entityId;
    }

    public StringFilter getEntityType() {
        return entityType;
    }

    public Optional<StringFilter> optionalEntityType() {
        return Optional.ofNullable(entityType);
    }

    public StringFilter entityType() {
        if (entityType == null) {
            setEntityType(new StringFilter());
        }
        return entityType;
    }

    public void setEntityType(StringFilter entityType) {
        this.entityType = entityType;
    }

    public ZonedDateTimeFilter getAddedAt() {
        return addedAt;
    }

    public Optional<ZonedDateTimeFilter> optionalAddedAt() {
        return Optional.ofNullable(addedAt);
    }

    public ZonedDateTimeFilter addedAt() {
        if (addedAt == null) {
            setAddedAt(new ZonedDateTimeFilter());
        }
        return addedAt;
    }

    public void setAddedAt(ZonedDateTimeFilter addedAt) {
        this.addedAt = addedAt;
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
        final UserFavoriteCriteria that = (UserFavoriteCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(favoriteType, that.favoriteType) &&
            Objects.equals(entityId, that.entityId) &&
            Objects.equals(entityType, that.entityType) &&
            Objects.equals(addedAt, that.addedAt) &&
            Objects.equals(userId, that.userId) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(playerId, that.playerId) &&
            Objects.equals(gameId, that.gameId) &&
            Objects.equals(tournamentId, that.tournamentId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, favoriteType, entityId, entityType, addedAt, userId, teamId, playerId, gameId, tournamentId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserFavoriteCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalFavoriteType().map(f -> "favoriteType=" + f + ", ").orElse("") +
            optionalEntityId().map(f -> "entityId=" + f + ", ").orElse("") +
            optionalEntityType().map(f -> "entityType=" + f + ", ").orElse("") +
            optionalAddedAt().map(f -> "addedAt=" + f + ", ").orElse("") +
            optionalUserId().map(f -> "userId=" + f + ", ").orElse("") +
            optionalTeamId().map(f -> "teamId=" + f + ", ").orElse("") +
            optionalPlayerId().map(f -> "playerId=" + f + ", ").orElse("") +
            optionalGameId().map(f -> "gameId=" + f + ", ").orElse("") +
            optionalTournamentId().map(f -> "tournamentId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
