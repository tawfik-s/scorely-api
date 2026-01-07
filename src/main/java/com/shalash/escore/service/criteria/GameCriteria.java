package com.shalash.escore.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Game} entity. This class is used
 * in {@link com.shalash.escore.web.rest.GameResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /games?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GameCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter name;

    private StringFilter icon;

    private StringFilter iconDark;

    private LongFilter teamId;

    private LongFilter playerId;

    private LongFilter tournamentId;

    private LongFilter newsId;

    private Boolean distinct;

    public GameCriteria() {}

    public GameCriteria(GameCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.name = other.optionalName().map(StringFilter::copy).orElse(null);
        this.icon = other.optionalIcon().map(StringFilter::copy).orElse(null);
        this.iconDark = other.optionalIconDark().map(StringFilter::copy).orElse(null);
        this.teamId = other.optionalTeamId().map(LongFilter::copy).orElse(null);
        this.playerId = other.optionalPlayerId().map(LongFilter::copy).orElse(null);
        this.tournamentId = other.optionalTournamentId().map(LongFilter::copy).orElse(null);
        this.newsId = other.optionalNewsId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public GameCriteria copy() {
        return new GameCriteria(this);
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

    public StringFilter getIcon() {
        return icon;
    }

    public Optional<StringFilter> optionalIcon() {
        return Optional.ofNullable(icon);
    }

    public StringFilter icon() {
        if (icon == null) {
            setIcon(new StringFilter());
        }
        return icon;
    }

    public void setIcon(StringFilter icon) {
        this.icon = icon;
    }

    public StringFilter getIconDark() {
        return iconDark;
    }

    public Optional<StringFilter> optionalIconDark() {
        return Optional.ofNullable(iconDark);
    }

    public StringFilter iconDark() {
        if (iconDark == null) {
            setIconDark(new StringFilter());
        }
        return iconDark;
    }

    public void setIconDark(StringFilter iconDark) {
        this.iconDark = iconDark;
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
        final GameCriteria that = (GameCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(name, that.name) &&
            Objects.equals(icon, that.icon) &&
            Objects.equals(iconDark, that.iconDark) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(playerId, that.playerId) &&
            Objects.equals(tournamentId, that.tournamentId) &&
            Objects.equals(newsId, that.newsId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, icon, iconDark, teamId, playerId, tournamentId, newsId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GameCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalName().map(f -> "name=" + f + ", ").orElse("") +
            optionalIcon().map(f -> "icon=" + f + ", ").orElse("") +
            optionalIconDark().map(f -> "iconDark=" + f + ", ").orElse("") +
            optionalTeamId().map(f -> "teamId=" + f + ", ").orElse("") +
            optionalPlayerId().map(f -> "playerId=" + f + ", ").orElse("") +
            optionalTournamentId().map(f -> "tournamentId=" + f + ", ").orElse("") +
            optionalNewsId().map(f -> "newsId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
