package com.shalash.escore.predection;

import java.util.Map;

public class PredictionCalculatorDTO {

    private Long drawScore;

    private Integer numberOfVotes;

    private Map<Long, Long> teamScores;

    public PredictionCalculatorDTO() {}

    public PredictionCalculatorDTO(Long drawScore, Integer numberOfVotes, Map<Long, Long> teamScores) {
        this.drawScore = drawScore;
        this.teamScores = teamScores;
        this.numberOfVotes = numberOfVotes;
    }

    public Integer getNumberOfVotes() {
        return numberOfVotes;
    }

    public void setNumberOfVotes(Integer numberOfVotes) {
        this.numberOfVotes = numberOfVotes;
    }

    public Long getDrawScore() {
        return drawScore;
    }

    public void setDrawScore(Long drawScore) {
        this.drawScore = drawScore;
    }

    public Map<Long, Long> getTeamScores() {
        return teamScores;
    }

    public void setTeamScores(Map<Long, Long> teamScores) {
        this.teamScores = teamScores;
    }
}
