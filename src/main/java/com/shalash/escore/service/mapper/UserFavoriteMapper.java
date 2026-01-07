package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.domain.User;
import com.shalash.escore.domain.UserFavorite;
import com.shalash.escore.service.dto.GameDTO;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.TournamentDTO;
import com.shalash.escore.service.dto.UserDTO;
import com.shalash.escore.service.dto.UserFavoriteDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link UserFavorite} and its DTO {@link UserFavoriteDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserFavoriteMapper extends EntityMapper<UserFavoriteDTO, UserFavorite> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userId")
    @Mapping(target = "team", source = "team", qualifiedByName = "teamId")
    @Mapping(target = "player", source = "player", qualifiedByName = "playerId")
    @Mapping(target = "game", source = "game", qualifiedByName = "gameId")
    @Mapping(target = "tournament", source = "tournament", qualifiedByName = "tournamentId")
    UserFavoriteDTO toDto(UserFavorite s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "logo", source = "logo")
    @Mapping(target = "region", source = "region")
    @Mapping(target = "logoDark", source = "logoDark")
    TeamDTO toDtoTeamId(Team team);

    @Named("playerId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "birthDate", source = "birthDate")
    @Mapping(target = "nationality", source = "nationality")
    @Mapping(target = "photo", source = "photo")
    @Mapping(target = "photoDark", source = "photoDark")
    @Mapping(target = "numberOfAchievements", source = "numberOfAchievements")
    @Mapping(target = "worldRanking", source = "worldRanking")
    @Mapping(target = "marketValue", source = "marketValue")
    PlayerDTO toDtoPlayerId(Player player);

    @Named("gameId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "icon", source = "icon")
    @Mapping(target = "iconDark", source = "iconDark")
    GameDTO toDtoGameId(Game game);

    @Named("tournamentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "organizer", source = "organizer")
    @Mapping(target = "logo", source = "logo")
    @Mapping(target = "logoDark", source = "logoDark")
    TournamentDTO toDtoTournamentId(Tournament tournament);
}
