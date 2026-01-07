package com.shalash.escore.repository;

import com.shalash.escore.domain.Prediction;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Prediction entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long>, JpaSpecificationExecutor<Prediction> {
    @Query("select prediction from Prediction prediction where prediction.user.login = ?#{authentication.name}")
    List<Prediction> findByUserIsCurrentUser();
}
