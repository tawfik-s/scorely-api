package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.domain.Transfer;
import com.shalash.escore.service.dto.GameDTO;
import com.shalash.escore.service.dto.NewsDTO;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.TournamentDTO;
import com.shalash.escore.service.dto.TransferDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link News} and its DTO {@link NewsDTO}.
 */
@Mapper(componentModel = "spring")
public interface NewsMapper extends EntityMapper<NewsDTO, News> {
    @Mapping(target = "games", source = "games", qualifiedByName = "gameIdSet")
    @Mapping(target = "teams", source = "teams", qualifiedByName = "teamIdSet")
    @Mapping(target = "tournaments", source = "tournaments", qualifiedByName = "tournamentIdSet")
    @Mapping(target = "players", source = "players", qualifiedByName = "playerIdSet")
    @Mapping(target = "transfers", source = "transfers", qualifiedByName = "transferIdSet")
    NewsDTO toDto(News s);

    @Mapping(target = "removeGame", ignore = true)
    @Mapping(target = "removeTeam", ignore = true)
    @Mapping(target = "removeTournament", ignore = true)
    @Mapping(target = "removePlayer", ignore = true)
    @Mapping(target = "removeTransfer", ignore = true)
    News toEntity(NewsDTO newsDTO);

    @Named("gameId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "icon", source = "icon")
    @Mapping(target = "iconDark", source = "iconDark")
    GameDTO toDtoGameId(Game game);

    @Named("gameIdSet")
    default Set<GameDTO> toDtoGameIdSet(Set<Game> game) {
        return game.stream().map(this::toDtoGameId).collect(Collectors.toSet());
    }

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "logo", source = "logo")
    @Mapping(target = "region", source = "region")
    @Mapping(target = "logoDark", source = "logoDark")
    TeamDTO toDtoTeamId(Team team);

    @Named("teamIdSet")
    default Set<TeamDTO> toDtoTeamIdSet(Set<Team> team) {
        return team.stream().map(this::toDtoTeamId).collect(Collectors.toSet());
    }

    @Named("tournamentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "organizer", source = "organizer")
    @Mapping(target = "logo", source = "logo")
    @Mapping(target = "logoDark", source = "logoDark")
    TournamentDTO toDtoTournamentId(Tournament tournament);

    @Named("tournamentIdSet")
    default Set<TournamentDTO> toDtoTournamentIdSet(Set<Tournament> tournament) {
        return tournament.stream().map(this::toDtoTournamentId).collect(Collectors.toSet());
    }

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

    @Named("playerIdSet")
    default Set<PlayerDTO> toDtoPlayerIdSet(Set<Player> player) {
        return player.stream().map(this::toDtoPlayerId).collect(Collectors.toSet());
    }

    @Named("transferId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TransferDTO toDtoTransferId(Transfer transfer);

    @Named("transferIdSet")
    default Set<TransferDTO> toDtoTransferIdSet(Set<Transfer> transfer) {
        return transfer.stream().map(this::toDtoTransferId).collect(Collectors.toSet());
    }
}
