package com.shalash.escore.service.criteria;

import com.shalash.escore.domain.enumeration.NewsStatus;
import com.shalash.escore.domain.enumeration.NewsType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.News} entity. This class is used
 * in {@link com.shalash.escore.web.rest.NewsResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /news?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class NewsCriteria implements Serializable, Criteria {

    /**
     * Class for filtering NewsStatus
     */
    public static class NewsStatusFilter extends Filter<NewsStatus> {

        public NewsStatusFilter() {}

        public NewsStatusFilter(NewsStatusFilter filter) {
            super(filter);
        }

        @Override
        public NewsStatusFilter copy() {
            return new NewsStatusFilter(this);
        }
    }

    /**
     * Class for filtering NewsType
     */
    public static class NewsTypeFilter extends Filter<NewsType> {

        public NewsTypeFilter() {}

        public NewsTypeFilter(NewsTypeFilter filter) {
            super(filter);
        }

        @Override
        public NewsTypeFilter copy() {
            return new NewsTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter title;

    private StringFilter summary;

    private StringFilter videoUrl;

    private ZonedDateTimeFilter publishDate;

    private StringFilter authorName;

    private StringFilter authorPicture;

    private StringFilter authorProfile;

    private StringFilter externalUrl;

    private NewsStatusFilter status;

    private NewsTypeFilter newsType;

    private LongFilter gameId;

    private LongFilter teamId;

    private LongFilter tournamentId;

    private LongFilter playerId;

    private LongFilter transferId;

    private Boolean distinct;

    public NewsCriteria() {}

    public NewsCriteria(NewsCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.title = other.optionalTitle().map(StringFilter::copy).orElse(null);
        this.summary = other.optionalSummary().map(StringFilter::copy).orElse(null);
        this.videoUrl = other.optionalVideoUrl().map(StringFilter::copy).orElse(null);
        this.publishDate = other.optionalPublishDate().map(ZonedDateTimeFilter::copy).orElse(null);
        this.authorName = other.optionalAuthorName().map(StringFilter::copy).orElse(null);
        this.authorPicture = other.optionalAuthorPicture().map(StringFilter::copy).orElse(null);
        this.authorProfile = other.optionalAuthorProfile().map(StringFilter::copy).orElse(null);
        this.externalUrl = other.optionalExternalUrl().map(StringFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(NewsStatusFilter::copy).orElse(null);
        this.newsType = other.optionalNewsType().map(NewsTypeFilter::copy).orElse(null);
        this.gameId = other.optionalGameId().map(LongFilter::copy).orElse(null);
        this.teamId = other.optionalTeamId().map(LongFilter::copy).orElse(null);
        this.tournamentId = other.optionalTournamentId().map(LongFilter::copy).orElse(null);
        this.playerId = other.optionalPlayerId().map(LongFilter::copy).orElse(null);
        this.transferId = other.optionalTransferId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public NewsCriteria copy() {
        return new NewsCriteria(this);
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

    public StringFilter getTitle() {
        return title;
    }

    public Optional<StringFilter> optionalTitle() {
        return Optional.ofNullable(title);
    }

    public StringFilter title() {
        if (title == null) {
            setTitle(new StringFilter());
        }
        return title;
    }

    public void setTitle(StringFilter title) {
        this.title = title;
    }

    public StringFilter getSummary() {
        return summary;
    }

    public Optional<StringFilter> optionalSummary() {
        return Optional.ofNullable(summary);
    }

    public StringFilter summary() {
        if (summary == null) {
            setSummary(new StringFilter());
        }
        return summary;
    }

    public void setSummary(StringFilter summary) {
        this.summary = summary;
    }

    public StringFilter getVideoUrl() {
        return videoUrl;
    }

    public Optional<StringFilter> optionalVideoUrl() {
        return Optional.ofNullable(videoUrl);
    }

    public StringFilter videoUrl() {
        if (videoUrl == null) {
            setVideoUrl(new StringFilter());
        }
        return videoUrl;
    }

    public void setVideoUrl(StringFilter videoUrl) {
        this.videoUrl = videoUrl;
    }

    public ZonedDateTimeFilter getPublishDate() {
        return publishDate;
    }

    public Optional<ZonedDateTimeFilter> optionalPublishDate() {
        return Optional.ofNullable(publishDate);
    }

    public ZonedDateTimeFilter publishDate() {
        if (publishDate == null) {
            setPublishDate(new ZonedDateTimeFilter());
        }
        return publishDate;
    }

    public void setPublishDate(ZonedDateTimeFilter publishDate) {
        this.publishDate = publishDate;
    }

    public StringFilter getAuthorName() {
        return authorName;
    }

    public Optional<StringFilter> optionalAuthorName() {
        return Optional.ofNullable(authorName);
    }

    public StringFilter authorName() {
        if (authorName == null) {
            setAuthorName(new StringFilter());
        }
        return authorName;
    }

    public void setAuthorName(StringFilter authorName) {
        this.authorName = authorName;
    }

    public StringFilter getAuthorPicture() {
        return authorPicture;
    }

    public Optional<StringFilter> optionalAuthorPicture() {
        return Optional.ofNullable(authorPicture);
    }

    public StringFilter authorPicture() {
        if (authorPicture == null) {
            setAuthorPicture(new StringFilter());
        }
        return authorPicture;
    }

    public void setAuthorPicture(StringFilter authorPicture) {
        this.authorPicture = authorPicture;
    }

    public StringFilter getAuthorProfile() {
        return authorProfile;
    }

    public Optional<StringFilter> optionalAuthorProfile() {
        return Optional.ofNullable(authorProfile);
    }

    public StringFilter authorProfile() {
        if (authorProfile == null) {
            setAuthorProfile(new StringFilter());
        }
        return authorProfile;
    }

    public void setAuthorProfile(StringFilter authorProfile) {
        this.authorProfile = authorProfile;
    }

    public StringFilter getExternalUrl() {
        return externalUrl;
    }

    public Optional<StringFilter> optionalExternalUrl() {
        return Optional.ofNullable(externalUrl);
    }

    public StringFilter externalUrl() {
        if (externalUrl == null) {
            setExternalUrl(new StringFilter());
        }
        return externalUrl;
    }

    public void setExternalUrl(StringFilter externalUrl) {
        this.externalUrl = externalUrl;
    }

    public NewsStatusFilter getStatus() {
        return status;
    }

    public Optional<NewsStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public NewsStatusFilter status() {
        if (status == null) {
            setStatus(new NewsStatusFilter());
        }
        return status;
    }

    public void setStatus(NewsStatusFilter status) {
        this.status = status;
    }

    public NewsTypeFilter getNewsType() {
        return newsType;
    }

    public Optional<NewsTypeFilter> optionalNewsType() {
        return Optional.ofNullable(newsType);
    }

    public NewsTypeFilter newsType() {
        if (newsType == null) {
            setNewsType(new NewsTypeFilter());
        }
        return newsType;
    }

    public void setNewsType(NewsTypeFilter newsType) {
        this.newsType = newsType;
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

    public LongFilter getTransferId() {
        return transferId;
    }

    public Optional<LongFilter> optionalTransferId() {
        return Optional.ofNullable(transferId);
    }

    public LongFilter transferId() {
        if (transferId == null) {
            setTransferId(new LongFilter());
        }
        return transferId;
    }

    public void setTransferId(LongFilter transferId) {
        this.transferId = transferId;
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
        final NewsCriteria that = (NewsCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(title, that.title) &&
            Objects.equals(summary, that.summary) &&
            Objects.equals(videoUrl, that.videoUrl) &&
            Objects.equals(publishDate, that.publishDate) &&
            Objects.equals(authorName, that.authorName) &&
            Objects.equals(authorPicture, that.authorPicture) &&
            Objects.equals(authorProfile, that.authorProfile) &&
            Objects.equals(externalUrl, that.externalUrl) &&
            Objects.equals(status, that.status) &&
            Objects.equals(newsType, that.newsType) &&
            Objects.equals(gameId, that.gameId) &&
            Objects.equals(teamId, that.teamId) &&
            Objects.equals(tournamentId, that.tournamentId) &&
            Objects.equals(playerId, that.playerId) &&
            Objects.equals(transferId, that.transferId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            title,
            summary,
            videoUrl,
            publishDate,
            authorName,
            authorPicture,
            authorProfile,
            externalUrl,
            status,
            newsType,
            gameId,
            teamId,
            tournamentId,
            playerId,
            transferId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "NewsCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTitle().map(f -> "title=" + f + ", ").orElse("") +
            optionalSummary().map(f -> "summary=" + f + ", ").orElse("") +
            optionalVideoUrl().map(f -> "videoUrl=" + f + ", ").orElse("") +
            optionalPublishDate().map(f -> "publishDate=" + f + ", ").orElse("") +
            optionalAuthorName().map(f -> "authorName=" + f + ", ").orElse("") +
            optionalAuthorPicture().map(f -> "authorPicture=" + f + ", ").orElse("") +
            optionalAuthorProfile().map(f -> "authorProfile=" + f + ", ").orElse("") +
            optionalExternalUrl().map(f -> "externalUrl=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalNewsType().map(f -> "newsType=" + f + ", ").orElse("") +
            optionalGameId().map(f -> "gameId=" + f + ", ").orElse("") +
            optionalTeamId().map(f -> "teamId=" + f + ", ").orElse("") +
            optionalTournamentId().map(f -> "tournamentId=" + f + ", ").orElse("") +
            optionalPlayerId().map(f -> "playerId=" + f + ", ").orElse("") +
            optionalTransferId().map(f -> "transferId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
