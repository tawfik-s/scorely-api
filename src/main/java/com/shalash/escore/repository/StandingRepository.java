package com.shalash.escore.repository;

import com.shalash.escore.domain.Standing;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Standing entity.
 */
@SuppressWarnings("unused")
@Repository
public interface StandingRepository extends JpaRepository<Standing, Long>, JpaSpecificationExecutor<Standing> {}
