package com.shalash.escore.service;

import com.shalash.escore.domain.Bracket;
import com.shalash.escore.repository.BracketRepository;
import com.shalash.escore.service.dto.BracketDTO;
import com.shalash.escore.service.mapper.BracketMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.Bracket}.
 */
@Service
@Transactional
public class BracketService {

    private static final Logger LOG = LoggerFactory.getLogger(BracketService.class);

    private final BracketRepository bracketRepository;

    private final BracketMapper bracketMapper;

    public BracketService(BracketRepository bracketRepository, BracketMapper bracketMapper) {
        this.bracketRepository = bracketRepository;
        this.bracketMapper = bracketMapper;
    }

    /**
     * Save a bracket.
     *
     * @param bracketDTO the entity to save.
     * @return the persisted entity.
     */
    public BracketDTO save(BracketDTO bracketDTO) {
        LOG.debug("Request to save Bracket : {}", bracketDTO);
        Bracket bracket = bracketMapper.toEntity(bracketDTO);
        bracket = bracketRepository.save(bracket);
        return bracketMapper.toDto(bracket);
    }

    /**
     * Update a bracket.
     *
     * @param bracketDTO the entity to save.
     * @return the persisted entity.
     */
    public BracketDTO update(BracketDTO bracketDTO) {
        LOG.debug("Request to update Bracket : {}", bracketDTO);
        Bracket bracket = bracketMapper.toEntity(bracketDTO);
        bracket = bracketRepository.save(bracket);
        return bracketMapper.toDto(bracket);
    }

    /**
     * Partially update a bracket.
     *
     * @param bracketDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<BracketDTO> partialUpdate(BracketDTO bracketDTO) {
        LOG.debug("Request to partially update Bracket : {}", bracketDTO);

        return bracketRepository
            .findById(bracketDTO.getId())
            .map(existingBracket -> {
                bracketMapper.partialUpdate(existingBracket, bracketDTO);

                return existingBracket;
            })
            .map(bracketRepository::save)
            .map(bracketMapper::toDto);
    }

    /**
     * Get one bracket by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<BracketDTO> findOne(Long id) {
        LOG.debug("Request to get Bracket : {}", id);
        return bracketRepository.findById(id).map(bracketMapper::toDto);
    }

    /**
     * Delete the bracket by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Bracket : {}", id);
        bracketRepository.deleteById(id);
    }
}
