package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.FavoriteCharacter;
import com.shalash.escore.domain.Player;
import com.shalash.escore.service.dto.FavoriteCharacterDTO;
import com.shalash.escore.service.dto.PlayerDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link FavoriteCharacter} and its DTO {@link FavoriteCharacterDTO}.
 */
@Mapper(componentModel = "spring")
public interface FavoriteCharacterMapper extends EntityMapper<FavoriteCharacterDTO, FavoriteCharacter> {
    @Mapping(target = "player", source = "player", qualifiedByName = "playerId")
    FavoriteCharacterDTO toDto(FavoriteCharacter s);

    @Named("playerId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PlayerDTO toDtoPlayerId(Player player);
}
