package com.shalash.escore.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Team} entity. This class is used
 * in {@link com.shalash.escore.web.rest.TeamResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /teams?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TeamCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter name;

    private StringFilter region;

    private StringFilter logo;

    private StringFilter logoDark;

    private LocalDateFilter foundedDate;

    private IntegerFilter worldRanking;

    private IntegerFilter numberOfAchievements;

    private LongFilter achievementsId;

    private LongFilter captainId;

    private LongFilter countryId;

    private LongFilter tournamentId;

    private LongFilter gameId;

    private LongFilter socialLinksId;

    private LongFilter matchId;

    private LongFilter playerId;

    private LongFilter newsId;

    private Boolean distinct;

    public TeamCriteria() {}

    public TeamCriteria(TeamCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.name = other.optionalName().map(StringFilter::copy).orElse(null);
        this.region = other.optionalRegion().map(StringFilter::copy).orElse(null);
        this.logo = other.optionalLogo().map(StringFilter::copy).orElse(null);
        this.logoDark = other.optionalLogoDark().map(StringFilter::copy).orElse(null);
        this.foundedDate = other.optionalFoundedDate().map(LocalDateFilter::copy).orElse(null);
        this.worldRanking = other.optionalWorldRanking().map(IntegerFilter::copy).orElse(null);
        this.numberOfAchievements = other.optionalNumberOfAchievements().map(IntegerFilter::copy).orElse(null);
        this.achievementsId = other.optionalAchievementsId().map(LongFilter::copy).orElse(null);
        this.captainId = other.optionalCaptainId().map(LongFilter::copy).orElse(null);
        this.countryId = other.optionalCountryId().map(LongFilter::copy).orElse(null);
        this.tournamentId = other.optionalTournamentId().map(LongFilter::copy).orElse(null);
        this.gameId = other.optionalGameId().map(LongFilter::copy).orElse(null);
        this.socialLinksId = other.optionalSocialLinksId().map(LongFilter::copy).orElse(null);
        this.matchId = other.optionalMatchId().map(LongFilter::copy).orElse(null);
        this.playerId = other.optionalPlayerId().map(LongFilter::copy).orElse(null);
        this.newsId = other.optionalNewsId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public TeamCriteria copy() {
        return new TeamCriteria(this);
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

    public StringFilter getRegion() {
        return region;
    }

    public Optional<StringFilter> optionalRegion() {
        return Optional.ofNullable(region);
    }

    public StringFilter region() {
        if (region == null) {
            setRegion(new StringFilter());
        }
        return region;
    }

    public void setRegion(StringFilter region) {
        this.region = region;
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

    public LocalDateFilter getFoundedDate() {
        return foundedDate;
    }

    public Optional<LocalDateFilter> optionalFoundedDate() {
        return Optional.ofNullable(foundedDate);
    }

    public LocalDateFilter foundedDate() {
        if (foundedDate == null) {
            setFoundedDate(new LocalDateFilter());
        }
        return foundedDate;
    }

    public void setFoundedDate(LocalDateFilter foundedDate) {
        this.foundedDate = foundedDate;
    }

    public IntegerFilter getWorldRanking() {
        return worldRanking;
    }

    public Optional<IntegerFilter> optionalWorldRanking() {
        return Optional.ofNullable(worldRanking);
    }

    public IntegerFilter worldRanking() {
        if (worldRanking == null) {
            setWorldRanking(new IntegerFilter());
        }
        return worldRanking;
    }

    public void setWorldRanking(IntegerFilter worldRanking) {
        this.worldRanking = worldRanking;
    }

    public IntegerFilter getNumberOfAchievements() {
        return numberOfAchievements;
    }

    public Optional<IntegerFilter> optionalNumberOfAchievements() {
        return Optional.ofNullable(numberOfAchievements);
    }

    public IntegerFilter numberOfAchievements() {
        if (numberOfAchievements == null) {
            setNumberOfAchievements(new IntegerFilter());
        }
        return numberOfAchievements;
    }

    public void setNumberOfAchievements(IntegerFilter numberOfAchievements) {
        this.numberOfAchievements = numberOfAchievements;
    }

    public LongFilter getAchievementsId() {
        return achievementsId;
    }

    public Optional<LongFilter> optionalAchievementsId() {
        return Optional.ofNullable(achievementsId);
    }

    public LongFilter achievementsId() {
        if (achievementsId == null) {
            setAchievementsId(new LongFilter());
        }
        return achievementsId;
    }

    public void setAchievementsId(LongFilter achievementsId) {
        this.achievementsId = achievementsId;
    }

    public LongFilter getCaptainId() {
        return captainId;
    }

    public Optional<LongFilter> optionalCaptainId() {
        return Optional.ofNullable(captainId);
    }

    public LongFilter captainId() {
        if (captainId == null) {
            setCaptainId(new LongFilter());
        }
        return captainId;
    }

    public void setCaptainId(LongFilter captainId) {
        this.captainId = captainId;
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
        final TeamCriteria that = (TeamCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(name, that.name) &&
            Objects.equals(region, that.region) &&
            Objects.equals(logo, that.logo) &&
            Objects.equals(logoDark, that.logoDark) &&
            Objects.equals(foundedDate, that.foundedDate) &&
            Objects.equals(worldRanking, that.worldRanking) &&
            Objects.equals(numberOfAchievements, that.numberOfAchievements) &&
            Objects.equals(achievementsId, that.achievementsId) &&
            Objects.equals(captainId, that.captainId) &&
            Objects.equals(countryId, that.countryId) &&
            Objects.equals(tournamentId, that.tournamentId) &&
            Objects.equals(gameId, that.gameId) &&
            Objects.equals(socialLinksId, that.socialLinksId) &&
            Objects.equals(matchId, that.matchId) &&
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
            region,
            logo,
            logoDark,
            foundedDate,
            worldRanking,
            numberOfAchievements,
            achievementsId,
            captainId,
            countryId,
            tournamentId,
            gameId,
            socialLinksId,
            matchId,
            playerId,
            newsId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TeamCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalName().map(f -> "name=" + f + ", ").orElse("") +
            optionalRegion().map(f -> "region=" + f + ", ").orElse("") +
            optionalLogo().map(f -> "logo=" + f + ", ").orElse("") +
            optionalLogoDark().map(f -> "logoDark=" + f + ", ").orElse("") +
            optionalFoundedDate().map(f -> "foundedDate=" + f + ", ").orElse("") +
            optionalWorldRanking().map(f -> "worldRanking=" + f + ", ").orElse("") +
            optionalNumberOfAchievements().map(f -> "numberOfAchievements=" + f + ", ").orElse("") +
            optionalAchievementsId().map(f -> "achievementsId=" + f + ", ").orElse("") +
            optionalCaptainId().map(f -> "captainId=" + f + ", ").orElse("") +
            optionalCountryId().map(f -> "countryId=" + f + ", ").orElse("") +
            optionalTournamentId().map(f -> "tournamentId=" + f + ", ").orElse("") +
            optionalGameId().map(f -> "gameId=" + f + ", ").orElse("") +
            optionalSocialLinksId().map(f -> "socialLinksId=" + f + ", ").orElse("") +
            optionalMatchId().map(f -> "matchId=" + f + ", ").orElse("") +
            optionalPlayerId().map(f -> "playerId=" + f + ", ").orElse("") +
            optionalNewsId().map(f -> "newsId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
