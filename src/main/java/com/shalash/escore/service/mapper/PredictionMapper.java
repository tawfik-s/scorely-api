package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.Prediction;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.User;
import com.shalash.escore.service.dto.MatchDTO;
import com.shalash.escore.service.dto.PredictionDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Prediction} and its DTO {@link PredictionDTO}.
 */
@Mapper(componentModel = "spring")
public interface PredictionMapper extends EntityMapper<PredictionDTO, Prediction> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userId")
    @Mapping(target = "match", source = "match", qualifiedByName = "matchId")
    @Mapping(target = "team", source = "team", qualifiedByName = "teamId")
    PredictionDTO toDto(Prediction s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("matchId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    MatchDTO toDtoMatchId(Match match);

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TeamDTO toDtoTeamId(Team team);
}
