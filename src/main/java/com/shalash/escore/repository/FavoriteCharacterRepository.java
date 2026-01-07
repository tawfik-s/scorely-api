package com.shalash.escore.repository;

import com.shalash.escore.domain.FavoriteCharacter;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the FavoriteCharacter entity.
 */
@SuppressWarnings("unused")
@Repository
public interface FavoriteCharacterRepository extends JpaRepository<FavoriteCharacter, Long>, JpaSpecificationExecutor<FavoriteCharacter> {}
