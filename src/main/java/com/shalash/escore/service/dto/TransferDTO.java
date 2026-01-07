package com.shalash.escore.service.dto;

import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.shalash.escore.domain.Transfer} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransferDTO implements Serializable {

    private Long id;

    @NotNull
    private ZonedDateTime transferDate;

    private BigDecimal transferFee;

    public Boolean getNotify() {
        return notify;
    }

    public void setNotify(Boolean notify) {
        this.notify = notify;
    }

    private Boolean notify;

    @Lob
    private String description;

    private PlayerDTO player;

    private TeamDTO fromTeam;

    private TeamDTO toTeam;

    private Set<NewsDTO> news = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ZonedDateTime getTransferDate() {
        return transferDate;
    }

    public void setTransferDate(ZonedDateTime transferDate) {
        this.transferDate = transferDate;
    }

    public BigDecimal getTransferFee() {
        return transferFee;
    }

    public void setTransferFee(BigDecimal transferFee) {
        this.transferFee = transferFee;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public PlayerDTO getPlayer() {
        return player;
    }

    public void setPlayer(PlayerDTO player) {
        this.player = player;
    }

    public TeamDTO getFromTeam() {
        return fromTeam;
    }

    public void setFromTeam(TeamDTO fromTeam) {
        this.fromTeam = fromTeam;
    }

    public TeamDTO getToTeam() {
        return toTeam;
    }

    public void setToTeam(TeamDTO toTeam) {
        this.toTeam = toTeam;
    }

    public Set<NewsDTO> getNews() {
        return news;
    }

    public void setNews(Set<NewsDTO> news) {
        this.news = news;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TransferDTO)) {
            return false;
        }

        TransferDTO transferDTO = (TransferDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, transferDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransferDTO{" +
            "id=" + getId() +
            ", transferDate='" + getTransferDate() + "'" +
            ", transferFee=" + getTransferFee() +
            ", description='" + getDescription() + "'" +
            ", player=" + getPlayer() +
            ", fromTeam=" + getFromTeam() +
            ", toTeam=" + getToTeam() +
            ", news=" + getNews() +
            "}";
    }
}
