package com.shalash.escore.web.rest;

import com.shalash.escore.repository.PredictionRepository;
import com.shalash.escore.service.PredictionQueryService;
import com.shalash.escore.service.PredictionService;
import com.shalash.escore.service.criteria.PredictionCriteria;
import com.shalash.escore.service.dto.PredictionDTO;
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
 * REST controller for managing {@link com.shalash.escore.domain.Prediction}.
 */
@RestController
@RequestMapping("/api/predictions")
public class PredictionResource {

    private static final Logger LOG = LoggerFactory.getLogger(PredictionResource.class);

    private static final String ENTITY_NAME = "prediction";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PredictionService predictionService;

    private final PredictionRepository predictionRepository;

    private final PredictionQueryService predictionQueryService;

    public PredictionResource(
        PredictionService predictionService,
        PredictionRepository predictionRepository,
        PredictionQueryService predictionQueryService
    ) {
        this.predictionService = predictionService;
        this.predictionRepository = predictionRepository;
        this.predictionQueryService = predictionQueryService;
    }

    /**
     * {@code POST  /predictions} : Create a new prediction.
     *
     * @param predictionDTO the predictionDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new predictionDTO, or with status {@code 400 (Bad Request)} if the prediction has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PredictionDTO> createPrediction(@Valid @RequestBody PredictionDTO predictionDTO) throws URISyntaxException {
        LOG.debug("REST request to save Prediction : {}", predictionDTO);
        if (predictionDTO.getId() != null) {
            throw new BadRequestAlertException("A new prediction cannot already have an ID", ENTITY_NAME, "idexists");
        }
        predictionDTO = predictionService.save(predictionDTO);
        return ResponseEntity.created(new URI("/api/predictions/" + predictionDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, predictionDTO.getId().toString()))
            .body(predictionDTO);
    }

    /**
     * {@code PUT  /predictions/:id} : Updates an existing prediction.
     *
     * @param id the id of the predictionDTO to save.
     * @param predictionDTO the predictionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated predictionDTO,
     * or with status {@code 400 (Bad Request)} if the predictionDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the predictionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PredictionDTO> updatePrediction(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PredictionDTO predictionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Prediction : {}, {}", id, predictionDTO);
        if (predictionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, predictionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!predictionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        predictionDTO = predictionService.update(predictionDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, predictionDTO.getId().toString()))
            .body(predictionDTO);
    }

    /**
     * {@code PATCH  /predictions/:id} : Partial updates given fields of an existing prediction, field will ignore if it is null
     *
     * @param id the id of the predictionDTO to save.
     * @param predictionDTO the predictionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated predictionDTO,
     * or with status {@code 400 (Bad Request)} if the predictionDTO is not valid,
     * or with status {@code 404 (Not Found)} if the predictionDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the predictionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PredictionDTO> partialUpdatePrediction(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PredictionDTO predictionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Prediction partially : {}, {}", id, predictionDTO);
        if (predictionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, predictionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!predictionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PredictionDTO> result = predictionService.partialUpdate(predictionDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, predictionDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /predictions} : get all the predictions.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of predictions in body.
     */
    @GetMapping("")
    public ResponseEntity<List<PredictionDTO>> getAllPredictions(
        PredictionCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Predictions by criteria: {}", criteria);

        Page<PredictionDTO> page = predictionQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /predictions/count} : count all the predictions.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countPredictions(PredictionCriteria criteria) {
        LOG.debug("REST request to count Predictions by criteria: {}", criteria);
        return ResponseEntity.ok().body(predictionQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /predictions/:id} : get the "id" prediction.
     *
     * @param id the id of the predictionDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the predictionDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PredictionDTO> getPrediction(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Prediction : {}", id);
        Optional<PredictionDTO> predictionDTO = predictionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(predictionDTO);
    }

    /**
     * {@code DELETE  /predictions/:id} : delete the "id" prediction.
     *
     * @param id the id of the predictionDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrediction(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Prediction : {}", id);
        predictionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
