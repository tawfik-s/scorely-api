package com.shalash.escore.web.rest;

import com.shalash.escore.repository.BracketRepository;
import com.shalash.escore.service.BracketQueryService;
import com.shalash.escore.service.BracketService;
import com.shalash.escore.service.criteria.BracketCriteria;
import com.shalash.escore.service.dto.BracketDTO;
import com.shalash.escore.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
 * REST controller for managing {@link com.shalash.escore.domain.Bracket}.
 */
@RestController
@RequestMapping("/api/brackets")
public class BracketResource {

    private static final Logger LOG = LoggerFactory.getLogger(BracketResource.class);

    private static final String ENTITY_NAME = "bracket";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final BracketService bracketService;

    private final BracketRepository bracketRepository;

    private final BracketQueryService bracketQueryService;

    public BracketResource(BracketService bracketService, BracketRepository bracketRepository, BracketQueryService bracketQueryService) {
        this.bracketService = bracketService;
        this.bracketRepository = bracketRepository;
        this.bracketQueryService = bracketQueryService;
    }

    /**
     * {@code POST  /brackets} : Create a new bracket.
     *
     * @param bracketDTO the bracketDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new bracketDTO, or with status {@code 400 (Bad Request)} if the bracket has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<BracketDTO> createBracket(@Valid @RequestBody BracketDTO bracketDTO) throws URISyntaxException {
        LOG.debug("REST request to save Bracket : {}", bracketDTO);
        if (bracketDTO.getId() != null) {
            throw new BadRequestAlertException("A new bracket cannot already have an ID", ENTITY_NAME, "idexists");
        }
        bracketDTO = bracketService.save(bracketDTO);
        return ResponseEntity.created(new URI("/api/brackets/" + bracketDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, bracketDTO.getId().toString()))
            .body(bracketDTO);
    }

    /**
     * {@code PUT  /brackets/:id} : Updates an existing bracket.
     *
     * @param id the id of the bracketDTO to save.
     * @param bracketDTO the bracketDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated bracketDTO,
     * or with status {@code 400 (Bad Request)} if the bracketDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the bracketDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<BracketDTO> updateBracket(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody BracketDTO bracketDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Bracket : {}, {}", id, bracketDTO);
        if (bracketDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, bracketDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!bracketRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        bracketDTO = bracketService.update(bracketDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, bracketDTO.getId().toString()))
            .body(bracketDTO);
    }

    /**
     * {@code PATCH  /brackets/:id} : Partial updates given fields of an existing bracket, field will ignore if it is null
     *
     * @param id the id of the bracketDTO to save.
     * @param bracketDTO the bracketDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated bracketDTO,
     * or with status {@code 400 (Bad Request)} if the bracketDTO is not valid,
     * or with status {@code 404 (Not Found)} if the bracketDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the bracketDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<BracketDTO> partialUpdateBracket(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody BracketDTO bracketDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Bracket partially : {}, {}", id, bracketDTO);
        if (bracketDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, bracketDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!bracketRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<BracketDTO> result = bracketService.partialUpdate(bracketDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, bracketDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /brackets} : get all the brackets.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of brackets in body.
     */
    @GetMapping("")
    public ResponseEntity<List<BracketDTO>> getAllBrackets(
        BracketCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Brackets by criteria: {}", criteria);

        Page<BracketDTO> page = bracketQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /brackets/count} : count all the brackets.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countBrackets(BracketCriteria criteria) {
        LOG.debug("REST request to count Brackets by criteria: {}", criteria);
        return ResponseEntity.ok().body(bracketQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /brackets/:id} : get the "id" bracket.
     *
     * @param id the id of the bracketDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the bracketDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BracketDTO> getBracket(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Bracket : {}", id);
        Optional<BracketDTO> bracketDTO = bracketService.findOne(id);
        return ResponseUtil.wrapOrNotFound(bracketDTO);
    }

    /**
     * {@code DELETE  /brackets/:id} : delete the "id" bracket.
     *
     * @param id the id of the bracketDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBracket(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Bracket : {}", id);
        bracketService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
