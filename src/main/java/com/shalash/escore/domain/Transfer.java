package com.shalash.escore.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * A Transfer.
 */
@Entity
@Table(name = "transfer")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Transfer implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "transfer_date", nullable = false)
    private ZonedDateTime transferDate;

    @Column(name = "transfer_fee", precision = 21, scale = 2)
    private BigDecimal transferFee;

    @Lob
    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "achievements", "country", "teams", "games", "tournaments", "socialLinks", "favoriteCharacters", "news", "lineups" },
        allowSetters = true
    )
    private Player player;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "achievements", "captain", "country", "tournaments", "games", "socialLinks", "matches", "players", "news" },
        allowSetters = true
    )
    private Team fromTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "achievements", "captain", "country", "tournaments", "games", "socialLinks", "matches", "players", "news" },
        allowSetters = true
    )
    private Team toTeam;

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "transfers")
    @JsonIgnoreProperties(value = { "games", "teams", "tournaments", "players", "transfers" }, allowSetters = true)
    private Set<News> news = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Transfer id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ZonedDateTime getTransferDate() {
        return this.transferDate;
    }

    public Transfer transferDate(ZonedDateTime transferDate) {
        this.setTransferDate(transferDate);
        return this;
    }

    public void setTransferDate(ZonedDateTime transferDate) {
        this.transferDate = transferDate;
    }

    public BigDecimal getTransferFee() {
        return this.transferFee;
    }

    public Transfer transferFee(BigDecimal transferFee) {
        this.setTransferFee(transferFee);
        return this;
    }

    public void setTransferFee(BigDecimal transferFee) {
        this.transferFee = transferFee;
    }

    public String getDescription() {
        return this.description;
    }

    public Transfer description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Player getPlayer() {
        return this.player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Transfer player(Player player) {
        this.setPlayer(player);
        return this;
    }

    public Team getFromTeam() {
        return this.fromTeam;
    }

    public void setFromTeam(Team team) {
        this.fromTeam = team;
    }

    public Transfer fromTeam(Team team) {
        this.setFromTeam(team);
        return this;
    }

    public Team getToTeam() {
        return this.toTeam;
    }

    public void setToTeam(Team team) {
        this.toTeam = team;
    }

    public Transfer toTeam(Team team) {
        this.setToTeam(team);
        return this;
    }

    public Set<News> getNews() {
        return this.news;
    }

    public void setNews(Set<News> news) {
        if (this.news != null) {
            this.news.forEach(i -> i.removeTransfer(this));
        }
        if (news != null) {
            news.forEach(i -> i.addTransfer(this));
        }
        this.news = news;
    }

    public Transfer news(Set<News> news) {
        this.setNews(news);
        return this;
    }

    public Transfer addNews(News news) {
        this.news.add(news);
        news.getTransfers().add(this);
        return this;
    }

    public Transfer removeNews(News news) {
        this.news.remove(news);
        news.getTransfers().remove(this);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Transfer)) {
            return false;
        }
        return getId() != null && getId().equals(((Transfer) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Transfer{" +
            "id=" + getId() +
            ", transferDate='" + getTransferDate() + "'" +
            ", transferFee=" + getTransferFee() +
            ", description='" + getDescription() + "'" +
            "}";
    }
}
