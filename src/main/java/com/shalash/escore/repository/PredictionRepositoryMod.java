package com.shalash.escore.repository;

import com.shalash.escore.domain.Prediction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PredictionRepositoryMod extends JpaRepository<Prediction, Long> {
    List<Prediction> findPredictionByMatch_Id(Long matchId);
}
