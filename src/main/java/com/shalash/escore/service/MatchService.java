package com.shalash.escore.service;

import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.enumeration.FavoriteType;
import com.shalash.escore.notification.FCMService;
import com.shalash.escore.notification.NotificationRequest;
import com.shalash.escore.repository.MatchRepository;
import com.shalash.escore.service.dto.MatchDTO;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.mapper.MatchMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.Match}.
 */
@Service
@Transactional
public class MatchService {

    private static final Logger LOG = LoggerFactory.getLogger(MatchService.class);

    private final MatchRepository matchRepository;

    private final MatchMapper matchMapper;

    private final FCMService fcmService;

    public MatchService(MatchRepository matchRepository, MatchMapper matchMapper, FCMService fcmService) {
        this.matchRepository = matchRepository;
        this.matchMapper = matchMapper;
        this.fcmService = fcmService;
    }

    /**
     * Save a match.
     *
     * @param matchDTO the entity to save.
     * @return the persisted entity.
     */
    public MatchDTO save(MatchDTO matchDTO) {
        LOG.debug("Request to save Match : {}", matchDTO);
        Match match = matchMapper.toEntity(matchDTO);
        match = matchRepository.save(match);
        MatchDTO savedDTO = matchMapper.toDto(match);
        // notification logic: notify tournament and participating teams when a new match is added to a tournament
        try {
            if (savedDTO.getTournament() != null && savedDTO.getTournament().getId() != null) {
                List<String> topics = new ArrayList<>();
                topics.add(FavoriteType.TOURNAMENT + "_" + savedDTO.getTournament().getId());
                if (savedDTO.getTeams() != null && !savedDTO.getTeams().isEmpty()) {
                    for (TeamDTO team : savedDTO.getTeams()) {
                        if (team != null && team.getId() != null) {
                            topics.add(FavoriteType.TEAM + "_" + team.getId());
                        }
                    }
                }
                // Build a readable message body
                String teamNames =
                    (savedDTO.getTeams() == null ? List.<TeamDTO>of() : new ArrayList<>(savedDTO.getTeams())).stream()
                        .filter(t -> t != null && t.getName() != null && !t.getName().isBlank())
                        .map(TeamDTO::getName)
                        .distinct()
                        .collect(Collectors.joining(" vs "));
                String tournamentName = savedDTO.getTournament().getName();
                String body =
                    (tournamentName != null && !tournamentName.isBlank() ? "New match in " + tournamentName : "New match scheduled") +
                    (teamNames.isBlank() ? "" : ": " + teamNames);

                NotificationRequest notificationRequest = NotificationRequest.builder().title("Match Update").body(body).build();
                fcmService.sendMessageToAnyOfTopics(notificationRequest, topics);
            }
        } catch (Exception e) {
            LOG.error("Error while sending match notification : {}", savedDTO, e);
        }
        return savedDTO;
    }

    /**
     * Update a match.
     *
     * @param matchDTO the entity to save.
     * @return the persisted entity.
     */
    public MatchDTO update(MatchDTO matchDTO) {
        LOG.debug("Request to update Match : {}", matchDTO);
        Match match = matchMapper.toEntity(matchDTO);
        match = matchRepository.save(match);
        return matchMapper.toDto(match);
    }

    /**
     * Partially update a match.
     *
     * @param matchDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<MatchDTO> partialUpdate(MatchDTO matchDTO) {
        LOG.debug("Request to partially update Match : {}", matchDTO);

        return matchRepository
            .findById(matchDTO.getId())
            .map(existingMatch -> {
                matchMapper.partialUpdate(existingMatch, matchDTO);

                return existingMatch;
            })
            .map(matchRepository::save)
            .map(matchMapper::toDto);
    }

    /**
     * Get all the matches with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<MatchDTO> findAllWithEagerRelationships(Pageable pageable) {
        return matchRepository.findAllWithEagerRelationships(pageable).map(matchMapper::toDto);
    }

    /**
     * Get one match by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<MatchDTO> findOne(Long id) {
        LOG.debug("Request to get Match : {}", id);
        return matchRepository.findOneWithEagerRelationships(id).map(matchMapper::toDto);
    }

    /**
     * Delete the match by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Match : {}", id);
        matchRepository.deleteById(id);
    }
}
