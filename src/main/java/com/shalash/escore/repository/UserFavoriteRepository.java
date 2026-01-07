package com.shalash.escore.repository;

import com.shalash.escore.domain.UserFavorite;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the UserFavorite entity.
 */
@SuppressWarnings("unused")
@Repository
public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long>, JpaSpecificationExecutor<UserFavorite> {
    @Query("select userFavorite from UserFavorite userFavorite where userFavorite.user.login = ?#{authentication.name}")
    List<UserFavorite> findByUserIsCurrentUser();

    long countByTeam_Id(Long id);

    long countByPlayer_Id(Long id);
}
