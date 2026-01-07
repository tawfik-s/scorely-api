package com.shalash.escore.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Player} entity. This class is used
 * in {@link com.shalash.escore.web.rest.PlayerResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /players?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PlayerCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter firstName;

    private StringFilter lastName;

    private LocalDateFilter birthDate;

    private StringFilter nationality;

    private StringFilter photo;

    private StringFilter photoDark;

    private StringFilter socialLink;

    private BigDecimalFilter totalEarnings;

    private StringFilter mainGame;

    private IntegerFilter numberOfAchievements;

    private BigDecimalFilter marketValue;

    private IntegerFilter worldRanking;

    private LongFilter achievementsId;

    private LongFilter countryId;

    private LongFilter teamId;

    private LongFilter gameId;

    private LongFilter tournamentId;

    private LongFilter socialLinksId;

    private LongFilter favoriteCharactersId;

    private LongFilter newsId;

    private LongFilter lineupId;

    private Boolean distinct;

    public PlayerCriteria() {}

    public PlayerCriteria(PlayerCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.firstName = other.optionalFirstName().map(StringFilter::copy).orElse(null);
        this.lastName = other.optionalLastName().map(StringFilter::copy).orElse(null);
        this.birthDate = other.optionalBirthDate().map(LocalDateFilter::copy).orElse(null);
        this.nationality = other.optionalNationality().map(StringFilter::copy).orElse(null);
        this.photo = other.optionalPhoto().map(StringFilter::copy).orElse(null);
        this.photoDark = other.optionalPhotoDark().map(StringFilter::copy).orElse(null);
        this.socialLink = other.optionalSocialLink().map(StringFilter::copy).orElse(null);
        this.totalEarnings = other.optionalTotalEarnings().map(BigDecimalFilter::copy).orElse(null);
        this.mainGame = other.optionalMainGame().map(StringFilter::copy).orElse(null);
        this.numberOfAchievements = other.optionalNumberOfAchievements().map(IntegerFilter::copy).orElse(null);
        this.marketValue = other.optionalMarketValue().map(BigDecimalFilter::copy).orElse(null);
        this.worldRanking = other.optionalWorldRanking().map(IntegerFilter::copy).orElse(null);
        this.achievementsId = other.optionalAchievementsId().map(LongFilter::copy).orElse(null);
        this.countryId = other.optionalCountryId().map(LongFilter::copy).orElse(null);
        this.teamId = other.optionalTeamId().map(LongFilter::copy).orElse(null);
        this.gameId = other.optionalGameId().map(LongFilter::copy).orElse(null);
        this.tournamentId = other.optionalTournamentId().map(LongFilter::copy).orElse(null);
        this.socialLinksId = other.optionalSocialLinksId().map(LongFilter::copy).orElse(null);
        this.favoriteCharactersId = other.optionalFavoriteCharactersId().map(LongFilter::copy).orElse(null);
        this.newsId = other.optionalNewsId().map(LongFilter::copy).orElse(null);
        this.lineupId = other.optionalLineupId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public PlayerCriteria copy() {
        return new PlayerCriteria(this);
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

    public StringFilter getFirstName() {
        return firstName;
    }

    public Optional<StringFilter> optionalFirstName() {
        return Optional.ofNullable(firstName);
    }

    public StringFilter firstName() {
        if (firstName == null) {
            setFirstName(new StringFilter());
        }
        return firstName;
    }

    public void setFirstName(StringFilter firstName) {
        this.firstName = firstName;
    }

    public StringFilter getLastName() {
        return lastName;
    }

    public Optional<StringFilter> optionalLastName() {
        return Optional.ofNullable(lastName);
    }

    public StringFilter lastName() {
        if (lastName == null) {
            setLastName(new StringFilter());
        }
        return lastName;
    }

    public void setLastName(StringFilter lastName) {
        this.lastName = lastName;
    }

    public LocalDateFilter getBirthDate() {
        return birthDate;
    }

    public Optional<LocalDateFilter> optionalBirthDate() {
        return Optional.ofNullable(birthDate);
    }

    public LocalDateFilter birthDate() {
        if (birthDate == null) {
            setBirthDate(new LocalDateFilter());
        }
        return birthDate;
    }

    public void setBirthDate(LocalDateFilter birthDate) {
        this.birthDate = birthDate;
    }

    public StringFilter getNationality() {
        return nationality;
    }

    public Optional<StringFilter> optionalNationality() {
        return Optional.ofNullable(nationality);
    }

    public StringFilter nationality() {
        if (nationality == null) {
            setNationality(new StringFilter());
        }
        return nationality;
    }

    public void setNationality(StringFilter nationality) {
        this.nationality = nationality;
    }

    public StringFilter getPhoto() {
        return photo;
    }

    public Optional<StringFilter> optionalPhoto() {
        return Optional.ofNullable(photo);
    }

    public StringFilter photo() {
        if (photo == null) {
            setPhoto(new StringFilter());
        }
        return photo;
    }

    public void setPhoto(StringFilter photo) {
        this.photo = photo;
    }

    public StringFilter getPhotoDark() {
        return photoDark;
    }

    public Optional<StringFilter> optionalPhotoDark() {
        return Optional.ofNullable(photoDark);
    }

    public StringFilter photoDark() {
        if (photoDark == null) {
            setPhotoDark(new StringFilter());
        }
        return photoDark;
    }

    public void setPhotoDark(StringFilter photoDark) {
        this.photoDark = photoDark;
    }

    public StringFilter getSocialLink() {
        return socialLink;
    }

    public Optional<StringFilter> optionalSocialLink() {
        return Optional.ofNullable(socialLink);
    }

    public StringFilter socialLink() {
        if (socialLink == null) {
            setSocialLink(new StringFilter());
        }
        return socialLink;
    }

    public void setSocialLink(StringFilter socialLink) {
        this.socialLink = socialLink;
    }

    public BigDecimalFilter getTotalEarnings() {
        return totalEarnings;
    }

    public Optional<BigDecimalFilter> optionalTotalEarnings() {
        return Optional.ofNullable(totalEarnings);
    }

    public BigDecimalFilter totalEarnings() {
        if (totalEarnings == null) {
            setTotalEarnings(new BigDecimalFilter());
        }
        return totalEarnings;
    }

    public void setTotalEarnings(BigDecimalFilter totalEarnings) {
        this.totalEarnings = totalEarnings;
    }

    public StringFilter getMainGame() {
        return mainGame;
    }

    public Optional<StringFilter> optionalMainGame() {
        return Optional.ofNullable(mainGame);
    }

    public StringFilter mainGame() {
        if (mainGame == null) {
            setMainGame(new StringFilter());
        }
        return mainGame;
    }

    public void setMainGame(StringFilter mainGame) {
        this.mainGame = mainGame;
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

    public BigDecimalFilter getMarketValue() {
        return marketValue;
    }

    public Optional<BigDecimalFilter> optionalMarketValue() {
        return Optional.ofNullable(marketValue);
    }

    public BigDecimalFilter marketValue() {
        if (marketValue == null) {
            setMarketValue(new BigDecimalFilter());
        }
        return marketValue;
    }

    public void setMarketValue(BigDecimalFilter marketValue) {
        this.marketValue = marketValue;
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

    public LongFilter getFavoriteCharactersId() {
        return favoriteCharactersId;
    }

    public Optional<LongFilter> optionalFavoriteCharactersId() {
        return Optional.ofNullable(favoriteCharactersId);
    }

    public LongFilter favoriteCharactersId() {
        if (favoriteCharactersId == null) {
            setFavoriteCharactersId(new LongFilter());
        }
        return favoriteCharactersId;
    }

    public void setFavoriteCharactersId(LongFilter favoriteCharactersId) {
        this.favoriteCharactersId = favoriteCharactersId;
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

    public LongFilter getLineupId() {
        return lineupId;
    }

    public Optional<LongFilter> optionalLineupId() {
        return Optional.ofNullable(lineupId);
    }

    public LongFilter lineupId() {
        if (lineupId == null) {
            setLineupId(new LongFilter());
        }
        return lineupId;
    }

    public void setLineupId(LongFilter lineupId) {
        this.lineupId = lineupId;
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
        final PlayerCriteria that = (PlayerCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(firstName, that.firstName) &&
            Objects.equals(lastName, that.lastName) &&
            Objects.equals(birthDate, that.birthDate) &&
            Objects.equals(nationality, that.nationality) &&
            Objects.equals(photo, that.photo) &&
            Objects.equals(photoDark, that.photoDark) &&
            Objects.equals(socialLink, that.socialLink) &&
            Objects.equals(totalEarnings, that.totalEarnings) &&
            Objects.equals(mainGame, that.mainGame) &&
            Objects.equals(numberOfAchievements, that.numberOfAchievements) &&
            Objects.equals(marketValue, that.marketValue) &&
            Objects.equals(worldRanking, that.worldRanking) &&
            Objects.equals(achievementsId, that.achievementsId) &&
            Objects.equals(countryId, that.countryId) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(gameId, that.gameId) &&
            Objects.equals(tournamentId, that.tournamentId) &&
            Objects.equals(socialLinksId, that.socialLinksId) &&
            Objects.equals(favoriteCharactersId, that.favoriteCharactersId) &&
            Objects.equals(newsId, that.newsId) &&
            Objects.equals(lineupId, that.lineupId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            firstName,
            lastName,
            birthDate,
            nationality,
            photo,
            photoDark,
            socialLink,
            totalEarnings,
            mainGame,
            numberOfAchievements,
            marketValue,
            worldRanking,
            achievementsId,
            countryId,
            teamId,
            gameId,
            tournamentId,
            socialLinksId,
            favoriteCharactersId,
            newsId,
            lineupId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PlayerCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalFirstName().map(f -> "firstName=" + f + ", ").orElse("") +
            optionalLastName().map(f -> "lastName=" + f + ", ").orElse("") +
            optionalBirthDate().map(f -> "birthDate=" + f + ", ").orElse("") +
            optionalNationality().map(f -> "nationality=" + f + ", ").orElse("") +
            optionalPhoto().map(f -> "photo=" + f + ", ").orElse("") +
            optionalPhotoDark().map(f -> "photoDark=" + f + ", ").orElse("") +
            optionalSocialLink().map(f -> "socialLink=" + f + ", ").orElse("") +
            optionalTotalEarnings().map(f -> "totalEarnings=" + f + ", ").orElse("") +
            optionalMainGame().map(f -> "mainGame=" + f + ", ").orElse("") +
            optionalNumberOfAchievements().map(f -> "numberOfAchievements=" + f + ", ").orElse("") +
            optionalMarketValue().map(f -> "marketValue=" + f + ", ").orElse("") +
            optionalWorldRanking().map(f -> "worldRanking=" + f + ", ").orElse("") +
            optionalAchievementsId().map(f -> "achievementsId=" + f + ", ").orElse("") +
            optionalCountryId().map(f -> "countryId=" + f + ", ").orElse("") +
            optionalTeamId().map(f -> "teamId=" + f + ", ").orElse("") +
            optionalGameId().map(f -> "gameId=" + f + ", ").orElse("") +
            optionalTournamentId().map(f -> "tournamentId=" + f + ", ").orElse("") +
            optionalSocialLinksId().map(f -> "socialLinksId=" + f + ", ").orElse("") +
            optionalFavoriteCharactersId().map(f -> "favoriteCharactersId=" + f + ", ").orElse("") +
            optionalNewsId().map(f -> "newsId=" + f + ", ").orElse("") +
            optionalLineupId().map(f -> "lineupId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
