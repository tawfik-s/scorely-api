package com.shalash.escore.repository;

import com.shalash.escore.domain.AvatarIcon;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AvatarIcon entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AvatarIconRepository extends JpaRepository<AvatarIcon, Long>, JpaSpecificationExecutor<AvatarIcon> {}
