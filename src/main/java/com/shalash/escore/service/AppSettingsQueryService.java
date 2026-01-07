package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.AppSettings;
import com.shalash.escore.repository.AppSettingsRepository;
import com.shalash.escore.service.criteria.AppSettingsCriteria;
import com.shalash.escore.service.dto.AppSettingsDTO;
import com.shalash.escore.service.mapper.AppSettingsMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link AppSettings} entities in the database.
 * The main input is a {@link AppSettingsCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link AppSettingsDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class AppSettingsQueryService extends QueryService<AppSettings> {

    private static final Logger LOG = LoggerFactory.getLogger(AppSettingsQueryService.class);

    private final AppSettingsRepository appSettingsRepository;

    private final AppSettingsMapper appSettingsMapper;

    public AppSettingsQueryService(AppSettingsRepository appSettingsRepository, AppSettingsMapper appSettingsMapper) {
        this.appSettingsRepository = appSettingsRepository;
        this.appSettingsMapper = appSettingsMapper;
    }

    /**
     * Return a {@link Page} of {@link AppSettingsDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<AppSettingsDTO> findByCriteria(AppSettingsCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<AppSettings> specification = createSpecification(criteria);
        return appSettingsRepository.findAll(specification, page).map(appSettingsMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(AppSettingsCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<AppSettings> specification = createSpecification(criteria);
        return appSettingsRepository.count(specification);
    }

    /**
     * Function to convert {@link AppSettingsCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<AppSettings> createSpecification(AppSettingsCriteria criteria) {
        Specification<AppSettings> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), AppSettings_.id),
                buildSpecification(criteria.getTheme(), AppSettings_.theme),
                buildSpecification(criteria.getLanguage(), AppSettings_.language),
                buildStringSpecification(criteria.getTwitterUrl(), AppSettings_.twitterUrl),
                buildStringSpecification(criteria.getInstagramUrl(), AppSettings_.instagramUrl)
            );
        }
        return specification;
    }
}
