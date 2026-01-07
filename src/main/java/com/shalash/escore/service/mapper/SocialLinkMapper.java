package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.SocialLink;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.dto.SocialLinkDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.TournamentDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SocialLink} and its DTO {@link SocialLinkDTO}.
 */
@Mapper(componentModel = "spring")
public interface SocialLinkMapper extends EntityMapper<SocialLinkDTO, SocialLink> {
    @Mapping(target = "player", source = "player", qualifiedByName = "playerId")
    @Mapping(target = "team", source = "team", qualifiedByName = "teamId")
    @Mapping(target = "tournament", source = "tournament", qualifiedByName = "tournamentId")
    SocialLinkDTO toDto(SocialLink s);

    @Named("playerId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PlayerDTO toDtoPlayerId(Player player);

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TeamDTO toDtoTeamId(Team team);

    @Named("tournamentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TournamentDTO toDtoTournamentId(Tournament tournament);
}
