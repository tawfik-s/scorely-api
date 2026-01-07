package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Standing;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.service.dto.StandingDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.TournamentDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Standing} and its DTO {@link StandingDTO}.
 */
@Mapper(componentModel = "spring")
public interface StandingMapper extends EntityMapper<StandingDTO, Standing> {
    @Mapping(target = "team", source = "team", qualifiedByName = "teamId")
    @Mapping(target = "tournament", source = "tournament", qualifiedByName = "tournamentId")
    StandingDTO toDto(Standing s);

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TeamDTO toDtoTeamId(Team team);

    @Named("tournamentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TournamentDTO toDtoTournamentId(Tournament tournament);
}
