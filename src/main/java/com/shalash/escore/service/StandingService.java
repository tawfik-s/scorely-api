package com.shalash.escore.service;

import com.shalash.escore.domain.Standing;
import com.shalash.escore.repository.StandingRepository;
import com.shalash.escore.service.dto.StandingDTO;
import com.shalash.escore.service.mapper.StandingMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.Standing}.
 */
@Service
@Transactional
public class StandingService {

    private static final Logger LOG = LoggerFactory.getLogger(StandingService.class);

    private final StandingRepository standingRepository;

    private final StandingMapper standingMapper;

    public StandingService(StandingRepository standingRepository, StandingMapper standingMapper) {
        this.standingRepository = standingRepository;
        this.standingMapper = standingMapper;
    }

    /**
     * Save a standing.
     *
     * @param standingDTO the entity to save.
     * @return the persisted entity.
     */
    public StandingDTO save(StandingDTO standingDTO) {
        LOG.debug("Request to save Standing : {}", standingDTO);
        Standing standing = standingMapper.toEntity(standingDTO);
        standing = standingRepository.save(standing);
        return standingMapper.toDto(standing);
    }

    /**
     * Update a standing.
     *
     * @param standingDTO the entity to save.
     * @return the persisted entity.
     */
    public StandingDTO update(StandingDTO standingDTO) {
        LOG.debug("Request to update Standing : {}", standingDTO);
        Standing standing = standingMapper.toEntity(standingDTO);
        standing = standingRepository.save(standing);
        return standingMapper.toDto(standing);
    }

    /**
     * Partially update a standing.
     *
     * @param standingDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<StandingDTO> partialUpdate(StandingDTO standingDTO) {
        LOG.debug("Request to partially update Standing : {}", standingDTO);

        return standingRepository
            .findById(standingDTO.getId())
            .map(existingStanding -> {
                standingMapper.partialUpdate(existingStanding, standingDTO);

                return existingStanding;
            })
            .map(standingRepository::save)
            .map(standingMapper::toDto);
    }

    /**
     * Get one standing by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<StandingDTO> findOne(Long id) {
        LOG.debug("Request to get Standing : {}", id);
        return standingRepository.findById(id).map(standingMapper::toDto);
    }

    /**
     * Delete the standing by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Standing : {}", id);
        standingRepository.deleteById(id);
    }
}
