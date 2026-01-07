package com.shalash.escore.predection;

import com.shalash.escore.domain.Prediction;
import com.shalash.escore.repository.PredictionRepositoryMod;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PredictionCalculatorService {

    @Autowired
    private PredictionRepositoryMod predictionRepository;

    @Transactional(readOnly = true)
    public PredictionCalculatorDTO predictWinners(Long matchId) {
        List<Prediction> predictionList = predictionRepository.findPredictionByMatch_Id(matchId);
        Map<Long, Long> teamScores = new HashMap<>();
        long draw = 0L;
        for (Prediction prediction : predictionList) {
            if (prediction.getTeam() == null) {
                draw++;
            } else {
                Long teamId = prediction.getTeam().getId();
                long current = teamScores.getOrDefault(teamId, 0L);
                teamScores.put(teamId, current + 1);
            }
        }
        return new PredictionCalculatorDTO(draw, predictionList.size(), teamScores);
    }
}
