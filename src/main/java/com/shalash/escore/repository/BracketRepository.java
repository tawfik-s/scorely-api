package com.shalash.escore.repository;

import com.shalash.escore.domain.Bracket;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Bracket entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BracketRepository extends JpaRepository<Bracket, Long>, JpaSpecificationExecutor<Bracket> {}
