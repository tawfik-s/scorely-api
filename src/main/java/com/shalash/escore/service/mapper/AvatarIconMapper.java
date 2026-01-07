package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.AvatarIcon;
import com.shalash.escore.service.dto.AvatarIconDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AvatarIcon} and its DTO {@link AvatarIconDTO}.
 */
@Mapper(componentModel = "spring")
public interface AvatarIconMapper extends EntityMapper<AvatarIconDTO, AvatarIcon> {}
