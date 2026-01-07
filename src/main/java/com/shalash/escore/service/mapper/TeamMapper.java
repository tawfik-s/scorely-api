package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Country;
import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.service.dto.CountryDTO;
import com.shalash.escore.service.dto.GameDTO;
import com.shalash.escore.service.dto.MatchDTO;
import com.shalash.escore.service.dto.NewsDTO;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.TournamentDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Team} and its DTO {@link TeamDTO}.
 */
@Mapper(componentModel = "spring")
public interface TeamMapper extends EntityMapper<TeamDTO, Team> {
    @Mapping(target = "captain", source = "captain", qualifiedByName = "playerId")
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "tournaments", source = "tournaments", qualifiedByName = "tournamentIdSet")
    @Mapping(target = "games", source = "games", qualifiedByName = "gameIdSet")
    @Mapping(target = "matches", source = "matches", qualifiedByName = "matchIdSet")
    @Mapping(target = "players", source = "players", qualifiedByName = "playerIdSet")
    @Mapping(target = "news", source = "news", qualifiedByName = "newsIdSet")
    TeamDTO toDto(Team s);

    @Mapping(target = "removeTournament", ignore = true)
    @Mapping(target = "removeGame", ignore = true)
    @Mapping(target = "matches", ignore = true)
    @Mapping(target = "removeMatch", ignore = true)
    @Mapping(target = "players", ignore = true)
    @Mapping(target = "removePlayer", ignore = true)
    @Mapping(target = "news", ignore = true)
    @Mapping(target = "removeNews", ignore = true)
    Team toEntity(TeamDTO teamDTO);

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

    @Named("countryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CountryDTO toDtoCountryId(Country country);

    @Named("tournamentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TournamentDTO toDtoTournamentId(Tournament tournament);

    @Named("tournamentIdSet")
    default Set<TournamentDTO> toDtoTournamentIdSet(Set<Tournament> tournament) {
        return tournament.stream().map(this::toDtoTournamentId).collect(Collectors.toSet());
    }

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

    @Named("matchId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    MatchDTO toDtoMatchId(Match match);

    @Named("matchIdSet")
    default Set<MatchDTO> toDtoMatchIdSet(Set<Match> match) {
        return match.stream().map(this::toDtoMatchId).collect(Collectors.toSet());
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
