package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.*;
import com.shalash.escore.service.dto.*;
import java.util.Set;
import java.util.stream.Collectors;
import jdk.jfr.Name;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Player} and its DTO {@link PlayerDTO}.
 */
@Mapper(componentModel = "spring")
public interface PlayerMapper extends EntityMapper<PlayerDTO, Player> {
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "teams", source = "teams", qualifiedByName = "teamIdSet")
    @Mapping(target = "games", source = "games", qualifiedByName = "gameIdSet")
    @Mapping(target = "tournaments", source = "tournaments", qualifiedByName = "tournamentIdSet")
    @Mapping(target = "news", source = "news", qualifiedByName = "newsIdSet")
    @Mapping(target = "favoriteCharacters", source = "favoriteCharacters", qualifiedByName = "favoriteCharactersIdSet")
    @Mapping(target = "lineups", source = "lineups", qualifiedByName = "lineupIdSet")
    @Mapping(target = "socialLinks", source = "socialLinks", qualifiedByName = "socialLinkIdSet")
    PlayerDTO toDto(Player s);

    @Mapping(target = "removeTeam", ignore = true)
    @Mapping(target = "removeGame", ignore = true)
    @Mapping(target = "removeTournament", ignore = true)
    @Mapping(target = "news", ignore = true)
    @Mapping(target = "removeNews", ignore = true)
    @Mapping(target = "lineups", ignore = true)
    @Mapping(target = "removeLineup", ignore = true)
    @Mapping(target = "favoriteCharacters", ignore = true)
    @Mapping(target = "socialLinks", ignore = true)
    Player toEntity(PlayerDTO playerDTO);

    @Named("countryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "image", source = "image")
    @Mapping(target = "name", source = "name")
    CountryDTO toDtoCountryId(Country country);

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

    @Name("favoriteCharactersId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "icon", source = "icon")
    @Mapping(target = "gameName", source = "gameName")
    FavoriteCharacterDTO toDtoFavoriteCharactersId(FavoriteCharacter favoriteCharacter);

    @Named("favoriteCharactersIdSet")
    default Set<FavoriteCharacterDTO> toDtoFavoriteCharactersIdSet(Set<FavoriteCharacter> favoriteCharacter) {
        return favoriteCharacter.stream().map(this::toDtoFavoriteCharactersId).collect(Collectors.toSet());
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

    @Named("lineupId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LineupDTO toDtoLineupId(Lineup lineup);

    @Named("lineupIdSet")
    default Set<LineupDTO> toDtoLineupIdSet(Set<Lineup> lineup) {
        return lineup.stream().map(this::toDtoLineupId).collect(Collectors.toSet());
    }

    // --- SocialLink ---
    @Named("socialLinkId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "icon", source = "icon")
    @Mapping(target = "url", source = "url")
    SocialLinkDTO toDtoSocialLinkId(SocialLink socialLink);

    @Named("socialLinkIdSet")
    default Set<SocialLinkDTO> toDtoSocialLinkIdSet(Set<SocialLink> socialLinks) {
        return socialLinks.stream().map(this::toDtoSocialLinkId).collect(Collectors.toSet());
    }
}
