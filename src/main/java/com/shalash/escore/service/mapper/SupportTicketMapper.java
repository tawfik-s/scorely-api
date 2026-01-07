package com.shalash.escore.service.mapper;

import com.shalash.escore.domain.SupportTicket;
import com.shalash.escore.domain.User;
import com.shalash.escore.service.dto.SupportTicketDTO;
import com.shalash.escore.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SupportTicket} and its DTO {@link SupportTicketDTO}.
 */
@Mapper(componentModel = "spring")
public interface SupportTicketMapper extends EntityMapper<SupportTicketDTO, SupportTicket> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userId")
    SupportTicketDTO toDto(SupportTicket s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);
}
