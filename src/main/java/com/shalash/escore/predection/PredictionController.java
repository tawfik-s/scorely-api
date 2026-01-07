package com.shalash.escore.predection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/predictions/calculator")
public class PredictionController {

    @Autowired
    private PredictionCalculatorService predictionCalculatorService;

    @GetMapping("/{matchId}")
    public PredictionCalculatorDTO getPredictionSummary(@PathVariable("matchId") Long matchId) {
        return predictionCalculatorService.predictWinners(matchId);
    }
}
