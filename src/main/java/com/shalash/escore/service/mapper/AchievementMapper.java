package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Achievement;
import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.service.dto.AchievementDTO;
import com.shalash.escore.service.dto.GameDTO;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.TournamentDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Achievement} and its DTO {@link AchievementDTO}.
 */
@Mapper(componentModel = "spring")
public interface AchievementMapper extends EntityMapper<AchievementDTO, Achievement> {
    @Mapping(target = "tournament", source = "tournament", qualifiedByName = "tournamentId")
    @Mapping(target = "game", source = "game", qualifiedByName = "gameId")
    @Mapping(target = "player", source = "player", qualifiedByName = "playerId")
    @Mapping(target = "team", source = "team", qualifiedByName = "teamId")
    AchievementDTO toDto(Achievement s);

    @Named("tournamentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TournamentDTO toDtoTournamentId(Tournament tournament);

    @Named("gameId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    GameDTO toDtoGameId(Game game);

    @Named("playerId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PlayerDTO toDtoPlayerId(Player player);

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TeamDTO toDtoTeamId(Team team);
}
