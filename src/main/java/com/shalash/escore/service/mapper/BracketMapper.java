package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Bracket;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.service.dto.BracketDTO;
import com.shalash.escore.service.dto.TournamentDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Bracket} and its DTO {@link BracketDTO}.
 */
@Mapper(componentModel = "spring")
public interface BracketMapper extends EntityMapper<BracketDTO, Bracket> {
    @Mapping(target = "tournament", source = "tournament", qualifiedByName = "tournamentId")
    BracketDTO toDto(Bracket s);

    @Named("tournamentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TournamentDTO toDtoTournamentId(Tournament tournament);
}
