package com.shalash.escore.web.rest;

import com.shalash.escore.repository.StandingRepository;
import com.shalash.escore.service.StandingQueryService;
import com.shalash.escore.service.StandingService;
import com.shalash.escore.service.criteria.StandingCriteria;
import com.shalash.escore.service.dto.StandingDTO;
import com.shalash.escore.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.shalash.escore.domain.Standing}.
 */
@RestController
@RequestMapping("/api/standings")
public class StandingResource {

    private static final Logger LOG = LoggerFactory.getLogger(StandingResource.class);

    private static final String ENTITY_NAME = "standing";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final StandingService standingService;

    private final StandingRepository standingRepository;

    private final StandingQueryService standingQueryService;

    public StandingResource(
        StandingService standingService,
        StandingRepository standingRepository,
        StandingQueryService standingQueryService
    ) {
        this.standingService = standingService;
        this.standingRepository = standingRepository;
        this.standingQueryService = standingQueryService;
    }

    /**
     * {@code POST  /standings} : Create a new standing.
     *
     * @param standingDTO the standingDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new standingDTO, or with status {@code 400 (Bad Request)} if the standing has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<StandingDTO> createStanding(@RequestBody StandingDTO standingDTO) throws URISyntaxException {
        LOG.debug("REST request to save Standing : {}", standingDTO);
        if (standingDTO.getId() != null) {
            throw new BadRequestAlertException("A new standing cannot already have an ID", ENTITY_NAME, "idexists");
        }
        standingDTO = standingService.save(standingDTO);
        return ResponseEntity.created(new URI("/api/standings/" + standingDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, standingDTO.getId().toString()))
            .body(standingDTO);
    }

    /**
     * {@code PUT  /standings/:id} : Updates an existing standing.
     *
     * @param id the id of the standingDTO to save.
     * @param standingDTO the standingDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated standingDTO,
     * or with status {@code 400 (Bad Request)} if the standingDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the standingDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<StandingDTO> updateStanding(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody StandingDTO standingDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Standing : {}, {}", id, standingDTO);
        if (standingDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, standingDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!standingRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        standingDTO = standingService.update(standingDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, standingDTO.getId().toString()))
            .body(standingDTO);
    }

    /**
     * {@code PATCH  /standings/:id} : Partial updates given fields of an existing standing, field will ignore if it is null
     *
     * @param id the id of the standingDTO to save.
     * @param standingDTO the standingDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated standingDTO,
     * or with status {@code 400 (Bad Request)} if the standingDTO is not valid,
     * or with status {@code 404 (Not Found)} if the standingDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the standingDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<StandingDTO> partialUpdateStanding(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody StandingDTO standingDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Standing partially : {}, {}", id, standingDTO);
        if (standingDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, standingDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!standingRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<StandingDTO> result = standingService.partialUpdate(standingDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, standingDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /standings} : get all the standings.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of standings in body.
     */
    @GetMapping("")
    public ResponseEntity<List<StandingDTO>> getAllStandings(
        StandingCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Standings by criteria: {}", criteria);

        Page<StandingDTO> page = standingQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /standings/count} : count all the standings.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countStandings(StandingCriteria criteria) {
        LOG.debug("REST request to count Standings by criteria: {}", criteria);
        return ResponseEntity.ok().body(standingQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /standings/:id} : get the "id" standing.
     *
     * @param id the id of the standingDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the standingDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<StandingDTO> getStanding(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Standing : {}", id);
        Optional<StandingDTO> standingDTO = standingService.findOne(id);
        return ResponseUtil.wrapOrNotFound(standingDTO);
    }

    /**
     * {@code DELETE  /standings/:id} : delete the "id" standing.
     *
     * @param id the id of the standingDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStanding(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Standing : {}", id);
        standingService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
