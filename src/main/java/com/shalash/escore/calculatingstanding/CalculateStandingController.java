package com.shalash.escore.calculatingstanding;

import com.shalash.escore.service.dto.StandingDTO;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/standings/calculator")
public class CalculateStandingController {

    @Autowired
    private CalculateStandingService calculateStandingService;

    @GetMapping("/{tournamentId}")
    public List<StandingDTO> getStandings(@PathVariable("tournamentId") Long tournamentId) {
        return calculateStandingService.getStandingsByCalculation(tournamentId);
    }
}
