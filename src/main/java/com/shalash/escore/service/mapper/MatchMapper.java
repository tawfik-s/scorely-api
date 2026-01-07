package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.service.dto.MatchDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.TournamentDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Match} and its DTO {@link MatchDTO}.
 */
@Mapper(componentModel = "spring")
public interface MatchMapper extends EntityMapper<MatchDTO, Match> {
    @Mapping(target = "tournament", source = "tournament", qualifiedByName = "tournamentId")
    @Mapping(target = "winningTeam", source = "winningTeam", qualifiedByName = "teamId")
    @Mapping(target = "teams", source = "teams", qualifiedByName = "teamIdSet")
    MatchDTO toDto(Match s);

    @Mapping(target = "removeTeam", ignore = true)
    Match toEntity(MatchDTO matchDTO);

    @Named("tournamentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "organizer", source = "organizer")
    @Mapping(target = "logo", source = "logo")
    @Mapping(target = "logoDark", source = "logoDark")
    @Mapping(target = "description", source = "description")
    TournamentDTO toDtoTournamentId(Tournament tournament);

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "logo", source = "logo")
    @Mapping(target = "region", source = "region")
    @Mapping(target = "logoDark", source = "logoDark")
    @Mapping(target = "description", source = "description")
    TeamDTO toDtoTeamId(Team team);

    @Named("teamIdSet")
    default Set<TeamDTO> toDtoTeamIdSet(Set<Team> team) {
        return team.stream().map(this::toDtoTeamId).collect(Collectors.toSet());
    }
}
