package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Lineup;
import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.service.dto.LineupDTO;
import com.shalash.escore.service.dto.MatchDTO;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.dto.TeamDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Lineup} and its DTO {@link LineupDTO}.
 */
@Mapper(componentModel = "spring")
public interface LineupMapper extends EntityMapper<LineupDTO, Lineup> {
    @Mapping(target = "match", source = "match", qualifiedByName = "matchId")
    @Mapping(target = "team", source = "team", qualifiedByName = "teamId")
    @Mapping(target = "players", source = "players", qualifiedByName = "playerIdSet")
    LineupDTO toDto(Lineup s);

    @Mapping(target = "removePlayer", ignore = true)
    Lineup toEntity(LineupDTO lineupDTO);

    @Named("matchId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    MatchDTO toDtoMatchId(Match match);

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TeamDTO toDtoTeamId(Team team);

    @Named("playerId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PlayerDTO toDtoPlayerId(Player player);

    @Named("playerIdSet")
    default Set<PlayerDTO> toDtoPlayerIdSet(Set<Player> player) {
        return player.stream().map(this::toDtoPlayerId).collect(Collectors.toSet());
    }
}
