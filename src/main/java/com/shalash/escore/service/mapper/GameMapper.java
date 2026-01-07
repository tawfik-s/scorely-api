package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.service.dto.GameDTO;
import com.shalash.escore.service.dto.NewsDTO;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.TournamentDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Game} and its DTO {@link GameDTO}.
 */
@Mapper(componentModel = "spring")
public interface GameMapper extends EntityMapper<GameDTO, Game> {
    @Mapping(target = "teams", source = "teams", qualifiedByName = "teamIdSet")
    @Mapping(target = "players", source = "players", qualifiedByName = "playerIdSet")
    @Mapping(target = "tournaments", source = "tournaments", qualifiedByName = "tournamentIdSet")
    @Mapping(target = "news", source = "news", qualifiedByName = "newsIdSet")
    GameDTO toDto(Game s);

    @Mapping(target = "teams", ignore = true)
    @Mapping(target = "removeTeam", ignore = true)
    @Mapping(target = "players", ignore = true)
    @Mapping(target = "removePlayer", ignore = true)
    @Mapping(target = "tournaments", ignore = true)
    @Mapping(target = "removeTournament", ignore = true)
    @Mapping(target = "news", ignore = true)
    @Mapping(target = "removeNews", ignore = true)
    Game toEntity(GameDTO gameDTO);

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TeamDTO toDtoTeamId(Team team);

    @Named("teamIdSet")
    default Set<TeamDTO> toDtoTeamIdSet(Set<Team> team) {
        return team.stream().map(this::toDtoTeamId).collect(Collectors.toSet());
    }

    @Named("playerId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PlayerDTO toDtoPlayerId(Player player);

    @Named("playerIdSet")
    default Set<PlayerDTO> toDtoPlayerIdSet(Set<Player> player) {
        return player.stream().map(this::toDtoPlayerId).collect(Collectors.toSet());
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

    @Named("newsId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    NewsDTO toDtoNewsId(News news);

    @Named("newsIdSet")
    default Set<NewsDTO> toDtoNewsIdSet(Set<News> news) {
        return news.stream().map(this::toDtoNewsId).collect(Collectors.toSet());
    }
}
