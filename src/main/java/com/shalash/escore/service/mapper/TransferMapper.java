package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Transfer;
import com.shalash.escore.service.dto.NewsDTO;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.dto.TransferDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Transfer} and its DTO {@link TransferDTO}.
 */
@Mapper(componentModel = "spring")
public interface TransferMapper extends EntityMapper<TransferDTO, Transfer> {
    @Mapping(target = "player", source = "player", qualifiedByName = "playerId")
    @Mapping(target = "fromTeam", source = "fromTeam", qualifiedByName = "teamId")
    @Mapping(target = "toTeam", source = "toTeam", qualifiedByName = "teamId")
    @Mapping(target = "news", source = "news", qualifiedByName = "newsIdSet")
    TransferDTO toDto(Transfer s);

    @Mapping(target = "news", ignore = true)
    @Mapping(target = "removeNews", ignore = true)
    Transfer toEntity(TransferDTO transferDTO);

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

    @Named("teamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "logo", source = "logo")
    @Mapping(target = "region", source = "region")
    @Mapping(target = "logoDark", source = "logoDark")
    TeamDTO toDtoTeamId(Team team);

    @Named("newsId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    NewsDTO toDtoNewsId(News news);

    @Named("newsIdSet")
    default Set<NewsDTO> toDtoNewsIdSet(Set<News> news) {
        return news.stream().map(this::toDtoNewsId).collect(Collectors.toSet());
    }
}
