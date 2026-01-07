package com.shalash.escore.web.rest;

import com.shalash.escore.repository.LineupRepository;
import com.shalash.escore.service.LineupQueryService;
import com.shalash.escore.service.LineupService;
import com.shalash.escore.service.criteria.LineupCriteria;
import com.shalash.escore.service.dto.LineupDTO;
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
 * REST controller for managing {@link com.shalash.escore.domain.Lineup}.
 */
@RestController
@RequestMapping("/api/lineups")
public class LineupResource {

    private static final Logger LOG = LoggerFactory.getLogger(LineupResource.class);

    private static final String ENTITY_NAME = "lineup";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LineupService lineupService;

    private final LineupRepository lineupRepository;

    private final LineupQueryService lineupQueryService;

    public LineupResource(LineupService lineupService, LineupRepository lineupRepository, LineupQueryService lineupQueryService) {
        this.lineupService = lineupService;
        this.lineupRepository = lineupRepository;
        this.lineupQueryService = lineupQueryService;
    }

    /**
     * {@code POST  /lineups} : Create a new lineup.
     *
     * @param lineupDTO the lineupDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new lineupDTO, or with status {@code 400 (Bad Request)} if the lineup has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<LineupDTO> createLineup(@RequestBody LineupDTO lineupDTO) throws URISyntaxException {
        LOG.debug("REST request to save Lineup : {}", lineupDTO);
        if (lineupDTO.getId() != null) {
            throw new BadRequestAlertException("A new lineup cannot already have an ID", ENTITY_NAME, "idexists");
        }
        lineupDTO = lineupService.save(lineupDTO);
        return ResponseEntity.created(new URI("/api/lineups/" + lineupDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, lineupDTO.getId().toString()))
            .body(lineupDTO);
    }

    /**
     * {@code PUT  /lineups/:id} : Updates an existing lineup.
     *
     * @param id the id of the lineupDTO to save.
     * @param lineupDTO the lineupDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated lineupDTO,
     * or with status {@code 400 (Bad Request)} if the lineupDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the lineupDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<LineupDTO> updateLineup(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody LineupDTO lineupDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Lineup : {}, {}", id, lineupDTO);
        if (lineupDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, lineupDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!lineupRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        lineupDTO = lineupService.update(lineupDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, lineupDTO.getId().toString()))
            .body(lineupDTO);
    }

    /**
     * {@code PATCH  /lineups/:id} : Partial updates given fields of an existing lineup, field will ignore if it is null
     *
     * @param id the id of the lineupDTO to save.
     * @param lineupDTO the lineupDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated lineupDTO,
     * or with status {@code 400 (Bad Request)} if the lineupDTO is not valid,
     * or with status {@code 404 (Not Found)} if the lineupDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the lineupDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<LineupDTO> partialUpdateLineup(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody LineupDTO lineupDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Lineup partially : {}, {}", id, lineupDTO);
        if (lineupDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, lineupDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!lineupRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<LineupDTO> result = lineupService.partialUpdate(lineupDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, lineupDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /lineups} : get all the lineups.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of lineups in body.
     */
    @GetMapping("")
    public ResponseEntity<List<LineupDTO>> getAllLineups(
        LineupCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Lineups by criteria: {}", criteria);

        Page<LineupDTO> page = lineupQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /lineups/count} : count all the lineups.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countLineups(LineupCriteria criteria) {
        LOG.debug("REST request to count Lineups by criteria: {}", criteria);
        return ResponseEntity.ok().body(lineupQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /lineups/:id} : get the "id" lineup.
     *
     * @param id the id of the lineupDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the lineupDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<LineupDTO> getLineup(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Lineup : {}", id);
        Optional<LineupDTO> lineupDTO = lineupService.findOne(id);
        return ResponseUtil.wrapOrNotFound(lineupDTO);
    }

    /**
     * {@code DELETE  /lineups/:id} : delete the "id" lineup.
     *
     * @param id the id of the lineupDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLineup(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Lineup : {}", id);
        lineupService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
