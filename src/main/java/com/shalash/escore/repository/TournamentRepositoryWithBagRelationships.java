package com.shalash.escore.repository;

import com.shalash.escore.domain.Tournament;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface TournamentRepositoryWithBagRelationships {
    Optional<Tournament> fetchBagRelationships(Optional<Tournament> tournament);

    List<Tournament> fetchBagRelationships(List<Tournament> tournaments);

    Page<Tournament> fetchBagRelationships(Page<Tournament> tournaments);
}
