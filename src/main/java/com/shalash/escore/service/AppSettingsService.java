package com.shalash.escore.service;

import com.shalash.escore.domain.AppSettings;
import com.shalash.escore.repository.AppSettingsRepository;
import com.shalash.escore.service.dto.AppSettingsDTO;
import com.shalash.escore.service.mapper.AppSettingsMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.AppSettings}.
 */
@Service
@Transactional
public class AppSettingsService {

    private static final Logger LOG = LoggerFactory.getLogger(AppSettingsService.class);

    private final AppSettingsRepository appSettingsRepository;

    private final AppSettingsMapper appSettingsMapper;

    public AppSettingsService(AppSettingsRepository appSettingsRepository, AppSettingsMapper appSettingsMapper) {
        this.appSettingsRepository = appSettingsRepository;
        this.appSettingsMapper = appSettingsMapper;
    }

    /**
     * Save a appSettings.
     *
     * @param appSettingsDTO the entity to save.
     * @return the persisted entity.
     */
    public AppSettingsDTO save(AppSettingsDTO appSettingsDTO) {
        LOG.debug("Request to save AppSettings : {}", appSettingsDTO);
        AppSettings appSettings = appSettingsMapper.toEntity(appSettingsDTO);
        appSettings = appSettingsRepository.save(appSettings);
        return appSettingsMapper.toDto(appSettings);
    }

    /**
     * Update a appSettings.
     *
     * @param appSettingsDTO the entity to save.
     * @return the persisted entity.
     */
    public AppSettingsDTO update(AppSettingsDTO appSettingsDTO) {
        LOG.debug("Request to update AppSettings : {}", appSettingsDTO);
        AppSettings appSettings = appSettingsMapper.toEntity(appSettingsDTO);
        appSettings = appSettingsRepository.save(appSettings);
        return appSettingsMapper.toDto(appSettings);
    }

    /**
     * Partially update a appSettings.
     *
     * @param appSettingsDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AppSettingsDTO> partialUpdate(AppSettingsDTO appSettingsDTO) {
        LOG.debug("Request to partially update AppSettings : {}", appSettingsDTO);

        return appSettingsRepository
            .findById(appSettingsDTO.getId())
            .map(existingAppSettings -> {
                appSettingsMapper.partialUpdate(existingAppSettings, appSettingsDTO);

                return existingAppSettings;
            })
            .map(appSettingsRepository::save)
            .map(appSettingsMapper::toDto);
    }

    /**
     * Get one appSettings by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AppSettingsDTO> findOne(Long id) {
        LOG.debug("Request to get AppSettings : {}", id);
        return appSettingsRepository.findById(id).map(appSettingsMapper::toDto);
    }

    /**
     * Delete the appSettings by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete AppSettings : {}", id);
        appSettingsRepository.deleteById(id);
    }
}
