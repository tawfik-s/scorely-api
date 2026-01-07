package com.shalash.escore.service;

import com.shalash.escore.domain.FavoriteCharacter;
import com.shalash.escore.repository.FavoriteCharacterRepository;
import com.shalash.escore.service.dto.FavoriteCharacterDTO;
import com.shalash.escore.service.mapper.FavoriteCharacterMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.FavoriteCharacter}.
 */
@Service
@Transactional
public class FavoriteCharacterService {

    private static final Logger LOG = LoggerFactory.getLogger(FavoriteCharacterService.class);

    private final FavoriteCharacterRepository favoriteCharacterRepository;

    private final FavoriteCharacterMapper favoriteCharacterMapper;

    public FavoriteCharacterService(
        FavoriteCharacterRepository favoriteCharacterRepository,
        FavoriteCharacterMapper favoriteCharacterMapper
    ) {
        this.favoriteCharacterRepository = favoriteCharacterRepository;
        this.favoriteCharacterMapper = favoriteCharacterMapper;
    }

    /**
     * Save a favoriteCharacter.
     *
     * @param favoriteCharacterDTO the entity to save.
     * @return the persisted entity.
     */
    public FavoriteCharacterDTO save(FavoriteCharacterDTO favoriteCharacterDTO) {
        LOG.debug("Request to save FavoriteCharacter : {}", favoriteCharacterDTO);
        FavoriteCharacter favoriteCharacter = favoriteCharacterMapper.toEntity(favoriteCharacterDTO);
        favoriteCharacter = favoriteCharacterRepository.save(favoriteCharacter);
        return favoriteCharacterMapper.toDto(favoriteCharacter);
    }

    /**
     * Update a favoriteCharacter.
     *
     * @param favoriteCharacterDTO the entity to save.
     * @return the persisted entity.
     */
    public FavoriteCharacterDTO update(FavoriteCharacterDTO favoriteCharacterDTO) {
        LOG.debug("Request to update FavoriteCharacter : {}", favoriteCharacterDTO);
        FavoriteCharacter favoriteCharacter = favoriteCharacterMapper.toEntity(favoriteCharacterDTO);
        favoriteCharacter = favoriteCharacterRepository.save(favoriteCharacter);
        return favoriteCharacterMapper.toDto(favoriteCharacter);
    }

    /**
     * Partially update a favoriteCharacter.
     *
     * @param favoriteCharacterDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<FavoriteCharacterDTO> partialUpdate(FavoriteCharacterDTO favoriteCharacterDTO) {
        LOG.debug("Request to partially update FavoriteCharacter : {}", favoriteCharacterDTO);

        return favoriteCharacterRepository
            .findById(favoriteCharacterDTO.getId())
            .map(existingFavoriteCharacter -> {
                favoriteCharacterMapper.partialUpdate(existingFavoriteCharacter, favoriteCharacterDTO);

                return existingFavoriteCharacter;
            })
            .map(favoriteCharacterRepository::save)
            .map(favoriteCharacterMapper::toDto);
    }

    /**
     * Get one favoriteCharacter by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<FavoriteCharacterDTO> findOne(Long id) {
        LOG.debug("Request to get FavoriteCharacter : {}", id);
        return favoriteCharacterRepository.findById(id).map(favoriteCharacterMapper::toDto);
    }

    /**
     * Delete the favoriteCharacter by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete FavoriteCharacter : {}", id);
        favoriteCharacterRepository.deleteById(id);
    }
}
