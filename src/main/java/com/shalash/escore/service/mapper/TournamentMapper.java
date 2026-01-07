package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.*;
import com.shalash.escore.service.dto.*;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Tournament} and its DTO {@link TournamentDTO}.
 */
@Mapper(componentModel = "spring")
public interface TournamentMapper extends EntityMapper<TournamentDTO, Tournament> {
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "games", source = "games", qualifiedByName = "gameIdSet")
    @Mapping(target = "teams", source = "teams", qualifiedByName = "teamIdSet")
    @Mapping(target = "players", source = "players", qualifiedByName = "playerIdSet")
    @Mapping(target = "news", source = "news", qualifiedByName = "newsIdSet")
    @Mapping(target = "socialLinks", source = "socialLinks", qualifiedByName = "socialLinkIdSet")
    TournamentDTO toDto(Tournament s);

    @Mapping(target = "removeGame", ignore = true)
    @Mapping(target = "teams", ignore = true)
    @Mapping(target = "removeTeam", ignore = true)
    @Mapping(target = "players", ignore = true)
    @Mapping(target = "removePlayer", ignore = true)
    @Mapping(target = "news", ignore = true)
    @Mapping(target = "removeNews", ignore = true)
    @Mapping(target = "socialLinks", ignore = true)
    Tournament toEntity(TournamentDTO tournamentDTO);

    @Named("countryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "image", source = "image")
    @Mapping(target = "name", source = "name")
    CountryDTO toDtoCountryId(Country country);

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

    @Named("playerId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PlayerDTO toDtoPlayerId(Player player);

    @Named("playerIdSet")
    default Set<PlayerDTO> toDtoPlayerIdSet(Set<Player> player) {
        return player.stream().map(this::toDtoPlayerId).collect(Collectors.toSet());
    }

    @Named("newsId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    NewsDTO toDtoNewsId(News news);

    @Named("newsIdSet")
    default Set<NewsDTO> toDtoNewsIdSet(Set<News> news) {
        return news.stream().map(this::toDtoNewsId).collect(Collectors.toSet());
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
