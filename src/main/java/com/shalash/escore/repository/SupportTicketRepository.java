package com.shalash.escore.repository;

import com.shalash.escore.domain.SupportTicket;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SupportTicket entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long>, JpaSpecificationExecutor<SupportTicket> {
    @Query("select supportTicket from SupportTicket supportTicket where supportTicket.user.login = ?#{authentication.name}")
    List<SupportTicket> findByUserIsCurrentUser();
}
