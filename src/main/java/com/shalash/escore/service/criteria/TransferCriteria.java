package com.shalash.escore.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.Transfer} entity. This class is used
 * in {@link com.shalash.escore.web.rest.TransferResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /transfers?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransferCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private ZonedDateTimeFilter transferDate;

    private BigDecimalFilter transferFee;

    private LongFilter playerId;

    private LongFilter fromTeamId;

    private LongFilter toTeamId;

    private LongFilter newsId;

    private Boolean distinct;

    public TransferCriteria() {}

    public TransferCriteria(TransferCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.transferDate = other.optionalTransferDate().map(ZonedDateTimeFilter::copy).orElse(null);
        this.transferFee = other.optionalTransferFee().map(BigDecimalFilter::copy).orElse(null);
        this.playerId = other.optionalPlayerId().map(LongFilter::copy).orElse(null);
        this.fromTeamId = other.optionalFromTeamId().map(LongFilter::copy).orElse(null);
        this.toTeamId = other.optionalToTeamId().map(LongFilter::copy).orElse(null);
        this.newsId = other.optionalNewsId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public TransferCriteria copy() {
        return new TransferCriteria(this);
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

    public ZonedDateTimeFilter getTransferDate() {
        return transferDate;
    }

    public Optional<ZonedDateTimeFilter> optionalTransferDate() {
        return Optional.ofNullable(transferDate);
    }

    public ZonedDateTimeFilter transferDate() {
        if (transferDate == null) {
            setTransferDate(new ZonedDateTimeFilter());
        }
        return transferDate;
    }

    public void setTransferDate(ZonedDateTimeFilter transferDate) {
        this.transferDate = transferDate;
    }

    public BigDecimalFilter getTransferFee() {
        return transferFee;
    }

    public Optional<BigDecimalFilter> optionalTransferFee() {
        return Optional.ofNullable(transferFee);
    }

    public BigDecimalFilter transferFee() {
        if (transferFee == null) {
            setTransferFee(new BigDecimalFilter());
        }
        return transferFee;
    }

    public void setTransferFee(BigDecimalFilter transferFee) {
        this.transferFee = transferFee;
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

    public LongFilter getFromTeamId() {
        return fromTeamId;
    }

    public Optional<LongFilter> optionalFromTeamId() {
        return Optional.ofNullable(fromTeamId);
    }

    public LongFilter fromTeamId() {
        if (fromTeamId == null) {
            setFromTeamId(new LongFilter());
        }
        return fromTeamId;
    }

    public void setFromTeamId(LongFilter fromTeamId) {
        this.fromTeamId = fromTeamId;
    }

    public LongFilter getToTeamId() {
        return toTeamId;
    }

    public Optional<LongFilter> optionalToTeamId() {
        return Optional.ofNullable(toTeamId);
    }

    public LongFilter toTeamId() {
        if (toTeamId == null) {
            setToTeamId(new LongFilter());
        }
        return toTeamId;
    }

    public void setToTeamId(LongFilter toTeamId) {
        this.toTeamId = toTeamId;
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
        final TransferCriteria that = (TransferCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(transferDate, that.transferDate) &&
            Objects.equals(transferFee, that.transferFee) &&
            Objects.equals(playerId, that.playerId) &&
            Objects.equals(fromTeamId, that.fromTeamId) &&
            Objects.equals(toTeamId, that.toTeamId) &&
            Objects.equals(newsId, that.newsId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, transferDate, transferFee, playerId, fromTeamId, toTeamId, newsId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransferCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTransferDate().map(f -> "transferDate=" + f + ", ").orElse("") +
            optionalTransferFee().map(f -> "transferFee=" + f + ", ").orElse("") +
            optionalPlayerId().map(f -> "playerId=" + f + ", ").orElse("") +
            optionalFromTeamId().map(f -> "fromTeamId=" + f + ", ").orElse("") +
            optionalToTeamId().map(f -> "toTeamId=" + f + ", ").orElse("") +
            optionalNewsId().map(f -> "newsId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
