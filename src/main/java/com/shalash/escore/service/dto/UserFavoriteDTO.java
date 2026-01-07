package com.shalash.escore.service.dto;

import com.shalash.escore.domain.enumeration.FavoriteType;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * A DTO for the {@link com.shalash.escore.domain.UserFavorite} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserFavoriteDTO implements Serializable {

    private Long id;

    @NotNull
    private FavoriteType favoriteType;

    @NotNull
    private Long entityId;

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    private String fcmToken;

    @NotNull
    private String entityType;

    @NotNull
    private ZonedDateTime addedAt;

    private UserDTO user;

    private TeamDTO team;

    private PlayerDTO player;

    private GameDTO game;

    private TournamentDTO tournament;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FavoriteType getFavoriteType() {
        return favoriteType;
    }

    public void setFavoriteType(FavoriteType favoriteType) {
        this.favoriteType = favoriteType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public ZonedDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(ZonedDateTime addedAt) {
        this.addedAt = addedAt;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public TeamDTO getTeam() {
        return team;
    }

    public void setTeam(TeamDTO team) {
        this.team = team;
    }

    public PlayerDTO getPlayer() {
        return player;
    }

    public void setPlayer(PlayerDTO player) {
        this.player = player;
    }

    public GameDTO getGame() {
        return game;
    }

    public void setGame(GameDTO game) {
        this.game = game;
    }

    public TournamentDTO getTournament() {
        return tournament;
    }

    public void setTournament(TournamentDTO tournament) {
        this.tournament = tournament;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserFavoriteDTO)) {
            return false;
        }

        UserFavoriteDTO userFavoriteDTO = (UserFavoriteDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, userFavoriteDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserFavoriteDTO{" +
            "id=" + getId() +
            ", favoriteType='" + getFavoriteType() + "'" +
            ", entityId=" + getEntityId() +
            ", entityType='" + getEntityType() + "'" +
            ", addedAt='" + getAddedAt() + "'" +
            ", user=" + getUser() +
            ", team=" + getTeam() +
            ", player=" + getPlayer() +
            ", game=" + getGame() +
            ", tournament=" + getTournament() +
            "}";
    }
}
