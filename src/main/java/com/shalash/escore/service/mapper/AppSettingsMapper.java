package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.AppSettings;
import com.shalash.escore.service.dto.AppSettingsDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AppSettings} and its DTO {@link AppSettingsDTO}.
 */
@Mapper(componentModel = "spring")
public interface AppSettingsMapper extends EntityMapper<AppSettingsDTO, AppSettings> {}
