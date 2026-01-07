package com.shalash.escore.web.rest;

import com.shalash.escore.repository.FavoriteCharacterRepository;
import com.shalash.escore.service.FavoriteCharacterQueryService;
import com.shalash.escore.service.FavoriteCharacterService;
import com.shalash.escore.service.criteria.FavoriteCharacterCriteria;
import com.shalash.escore.service.dto.FavoriteCharacterDTO;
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
 * REST controller for managing {@link com.shalash.escore.domain.FavoriteCharacter}.
 */
@RestController
@RequestMapping("/api/favorite-characters")
public class FavoriteCharacterResource {

    private static final Logger LOG = LoggerFactory.getLogger(FavoriteCharacterResource.class);

    private static final String ENTITY_NAME = "favoriteCharacter";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final FavoriteCharacterService favoriteCharacterService;

    private final FavoriteCharacterRepository favoriteCharacterRepository;

    private final FavoriteCharacterQueryService favoriteCharacterQueryService;

    public FavoriteCharacterResource(
        FavoriteCharacterService favoriteCharacterService,
        FavoriteCharacterRepository favoriteCharacterRepository,
        FavoriteCharacterQueryService favoriteCharacterQueryService
    ) {
        this.favoriteCharacterService = favoriteCharacterService;
        this.favoriteCharacterRepository = favoriteCharacterRepository;
        this.favoriteCharacterQueryService = favoriteCharacterQueryService;
    }

    /**
     * {@code POST  /favorite-characters} : Create a new favoriteCharacter.
     *
     * @param favoriteCharacterDTO the favoriteCharacterDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new favoriteCharacterDTO, or with status {@code 400 (Bad Request)} if the favoriteCharacter has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<FavoriteCharacterDTO> createFavoriteCharacter(@Valid @RequestBody FavoriteCharacterDTO favoriteCharacterDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save FavoriteCharacter : {}", favoriteCharacterDTO);
        if (favoriteCharacterDTO.getId() != null) {
            throw new BadRequestAlertException("A new favoriteCharacter cannot already have an ID", ENTITY_NAME, "idexists");
        }
        favoriteCharacterDTO = favoriteCharacterService.save(favoriteCharacterDTO);
        return ResponseEntity.created(new URI("/api/favorite-characters/" + favoriteCharacterDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, favoriteCharacterDTO.getId().toString()))
            .body(favoriteCharacterDTO);
    }

    /**
     * {@code PUT  /favorite-characters/:id} : Updates an existing favoriteCharacter.
     *
     * @param id the id of the favoriteCharacterDTO to save.
     * @param favoriteCharacterDTO the favoriteCharacterDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated favoriteCharacterDTO,
     * or with status {@code 400 (Bad Request)} if the favoriteCharacterDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the favoriteCharacterDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<FavoriteCharacterDTO> updateFavoriteCharacter(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody FavoriteCharacterDTO favoriteCharacterDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update FavoriteCharacter : {}, {}", id, favoriteCharacterDTO);
        if (favoriteCharacterDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, favoriteCharacterDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!favoriteCharacterRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        favoriteCharacterDTO = favoriteCharacterService.update(favoriteCharacterDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, favoriteCharacterDTO.getId().toString()))
            .body(favoriteCharacterDTO);
    }

    /**
     * {@code PATCH  /favorite-characters/:id} : Partial updates given fields of an existing favoriteCharacter, field will ignore if it is null
     *
     * @param id the id of the favoriteCharacterDTO to save.
     * @param favoriteCharacterDTO the favoriteCharacterDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated favoriteCharacterDTO,
     * or with status {@code 400 (Bad Request)} if the favoriteCharacterDTO is not valid,
     * or with status {@code 404 (Not Found)} if the favoriteCharacterDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the favoriteCharacterDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<FavoriteCharacterDTO> partialUpdateFavoriteCharacter(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody FavoriteCharacterDTO favoriteCharacterDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update FavoriteCharacter partially : {}, {}", id, favoriteCharacterDTO);
        if (favoriteCharacterDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, favoriteCharacterDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!favoriteCharacterRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<FavoriteCharacterDTO> result = favoriteCharacterService.partialUpdate(favoriteCharacterDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, favoriteCharacterDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /favorite-characters} : get all the favoriteCharacters.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of favoriteCharacters in body.
     */
    @GetMapping("")
    public ResponseEntity<List<FavoriteCharacterDTO>> getAllFavoriteCharacters(
        FavoriteCharacterCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get FavoriteCharacters by criteria: {}", criteria);

        Page<FavoriteCharacterDTO> page = favoriteCharacterQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /favorite-characters/count} : count all the favoriteCharacters.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countFavoriteCharacters(FavoriteCharacterCriteria criteria) {
        LOG.debug("REST request to count FavoriteCharacters by criteria: {}", criteria);
        return ResponseEntity.ok().body(favoriteCharacterQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /favorite-characters/:id} : get the "id" favoriteCharacter.
     *
     * @param id the id of the favoriteCharacterDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the favoriteCharacterDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<FavoriteCharacterDTO> getFavoriteCharacter(@PathVariable("id") Long id) {
        LOG.debug("REST request to get FavoriteCharacter : {}", id);
        Optional<FavoriteCharacterDTO> favoriteCharacterDTO = favoriteCharacterService.findOne(id);
        return ResponseUtil.wrapOrNotFound(favoriteCharacterDTO);
    }

    /**
     * {@code DELETE  /favorite-characters/:id} : delete the "id" favoriteCharacter.
     *
     * @param id the id of the favoriteCharacterDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFavoriteCharacter(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete FavoriteCharacter : {}", id);
        favoriteCharacterService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
