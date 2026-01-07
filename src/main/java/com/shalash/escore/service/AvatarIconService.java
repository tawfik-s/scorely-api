package com.shalash.escore.service;

import com.shalash.escore.domain.AvatarIcon;
import com.shalash.escore.repository.AvatarIconRepository;
import com.shalash.escore.service.dto.AvatarIconDTO;
import com.shalash.escore.service.mapper.AvatarIconMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.AvatarIcon}.
 */
@Service
@Transactional
public class AvatarIconService {

    private static final Logger LOG = LoggerFactory.getLogger(AvatarIconService.class);

    private final AvatarIconRepository avatarIconRepository;

    private final AvatarIconMapper avatarIconMapper;

    public AvatarIconService(AvatarIconRepository avatarIconRepository, AvatarIconMapper avatarIconMapper) {
        this.avatarIconRepository = avatarIconRepository;
        this.avatarIconMapper = avatarIconMapper;
    }

    /**
     * Save a avatarIcon.
     *
     * @param avatarIconDTO the entity to save.
     * @return the persisted entity.
     */
    public AvatarIconDTO save(AvatarIconDTO avatarIconDTO) {
        LOG.debug("Request to save AvatarIcon : {}", avatarIconDTO);
        AvatarIcon avatarIcon = avatarIconMapper.toEntity(avatarIconDTO);
        avatarIcon = avatarIconRepository.save(avatarIcon);
        return avatarIconMapper.toDto(avatarIcon);
    }

    /**
     * Update a avatarIcon.
     *
     * @param avatarIconDTO the entity to save.
     * @return the persisted entity.
     */
    public AvatarIconDTO update(AvatarIconDTO avatarIconDTO) {
        LOG.debug("Request to update AvatarIcon : {}", avatarIconDTO);
        AvatarIcon avatarIcon = avatarIconMapper.toEntity(avatarIconDTO);
        avatarIcon = avatarIconRepository.save(avatarIcon);
        return avatarIconMapper.toDto(avatarIcon);
    }

    /**
     * Partially update a avatarIcon.
     *
     * @param avatarIconDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AvatarIconDTO> partialUpdate(AvatarIconDTO avatarIconDTO) {
        LOG.debug("Request to partially update AvatarIcon : {}", avatarIconDTO);

        return avatarIconRepository
            .findById(avatarIconDTO.getId())
            .map(existingAvatarIcon -> {
                avatarIconMapper.partialUpdate(existingAvatarIcon, avatarIconDTO);

                return existingAvatarIcon;
            })
            .map(avatarIconRepository::save)
            .map(avatarIconMapper::toDto);
    }

    /**
     * Get one avatarIcon by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AvatarIconDTO> findOne(Long id) {
        LOG.debug("Request to get AvatarIcon : {}", id);
        return avatarIconRepository.findById(id).map(avatarIconMapper::toDto);
    }

    /**
     * Delete the avatarIcon by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete AvatarIcon : {}", id);
        avatarIconRepository.deleteById(id);
    }
}
