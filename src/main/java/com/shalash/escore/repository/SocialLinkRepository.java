package com.shalash.escore.repository;

import com.shalash.escore.domain.SocialLink;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SocialLink entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SocialLinkRepository extends JpaRepository<SocialLink, Long>, JpaSpecificationExecutor<SocialLink> {}
