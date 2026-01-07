package com.shalash.escore.web.rest;

import com.shalash.escore.repository.AvatarIconRepository;
import com.shalash.escore.service.AvatarIconQueryService;
import com.shalash.escore.service.AvatarIconService;
import com.shalash.escore.service.criteria.AvatarIconCriteria;
import com.shalash.escore.service.dto.AvatarIconDTO;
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
 * REST controller for managing {@link com.shalash.escore.domain.AvatarIcon}.
 */
@RestController
@RequestMapping("/api/avatar-icons")
public class AvatarIconResource {

    private static final Logger LOG = LoggerFactory.getLogger(AvatarIconResource.class);

    private static final String ENTITY_NAME = "avatarIcon";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AvatarIconService avatarIconService;

    private final AvatarIconRepository avatarIconRepository;

    private final AvatarIconQueryService avatarIconQueryService;

    public AvatarIconResource(
        AvatarIconService avatarIconService,
        AvatarIconRepository avatarIconRepository,
        AvatarIconQueryService avatarIconQueryService
    ) {
        this.avatarIconService = avatarIconService;
        this.avatarIconRepository = avatarIconRepository;
        this.avatarIconQueryService = avatarIconQueryService;
    }

    /**
     * {@code POST  /avatar-icons} : Create a new avatarIcon.
     *
     * @param avatarIconDTO the avatarIconDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new avatarIconDTO, or with status {@code 400 (Bad Request)} if the avatarIcon has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<AvatarIconDTO> createAvatarIcon(@Valid @RequestBody AvatarIconDTO avatarIconDTO) throws URISyntaxException {
        LOG.debug("REST request to save AvatarIcon : {}", avatarIconDTO);
        if (avatarIconDTO.getId() != null) {
            throw new BadRequestAlertException("A new avatarIcon cannot already have an ID", ENTITY_NAME, "idexists");
        }
        avatarIconDTO = avatarIconService.save(avatarIconDTO);
        return ResponseEntity.created(new URI("/api/avatar-icons/" + avatarIconDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, avatarIconDTO.getId().toString()))
            .body(avatarIconDTO);
    }

    /**
     * {@code PUT  /avatar-icons/:id} : Updates an existing avatarIcon.
     *
     * @param id the id of the avatarIconDTO to save.
     * @param avatarIconDTO the avatarIconDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated avatarIconDTO,
     * or with status {@code 400 (Bad Request)} if the avatarIconDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the avatarIconDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AvatarIconDTO> updateAvatarIcon(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AvatarIconDTO avatarIconDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update AvatarIcon : {}, {}", id, avatarIconDTO);
        if (avatarIconDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, avatarIconDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!avatarIconRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        avatarIconDTO = avatarIconService.update(avatarIconDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, avatarIconDTO.getId().toString()))
            .body(avatarIconDTO);
    }

    /**
     * {@code PATCH  /avatar-icons/:id} : Partial updates given fields of an existing avatarIcon, field will ignore if it is null
     *
     * @param id the id of the avatarIconDTO to save.
     * @param avatarIconDTO the avatarIconDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated avatarIconDTO,
     * or with status {@code 400 (Bad Request)} if the avatarIconDTO is not valid,
     * or with status {@code 404 (Not Found)} if the avatarIconDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the avatarIconDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AvatarIconDTO> partialUpdateAvatarIcon(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AvatarIconDTO avatarIconDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update AvatarIcon partially : {}, {}", id, avatarIconDTO);
        if (avatarIconDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, avatarIconDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!avatarIconRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AvatarIconDTO> result = avatarIconService.partialUpdate(avatarIconDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, avatarIconDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /avatar-icons} : get all the avatarIcons.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of avatarIcons in body.
     */
    @GetMapping("")
    public ResponseEntity<List<AvatarIconDTO>> getAllAvatarIcons(
        AvatarIconCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get AvatarIcons by criteria: {}", criteria);

        Page<AvatarIconDTO> page = avatarIconQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /avatar-icons/count} : count all the avatarIcons.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countAvatarIcons(AvatarIconCriteria criteria) {
        LOG.debug("REST request to count AvatarIcons by criteria: {}", criteria);
        return ResponseEntity.ok().body(avatarIconQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /avatar-icons/:id} : get the "id" avatarIcon.
     *
     * @param id the id of the avatarIconDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the avatarIconDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AvatarIconDTO> getAvatarIcon(@PathVariable("id") Long id) {
        LOG.debug("REST request to get AvatarIcon : {}", id);
        Optional<AvatarIconDTO> avatarIconDTO = avatarIconService.findOne(id);
        return ResponseUtil.wrapOrNotFound(avatarIconDTO);
    }

    /**
     * {@code DELETE  /avatar-icons/:id} : delete the "id" avatarIcon.
     *
     * @param id the id of the avatarIconDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAvatarIcon(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete AvatarIcon : {}", id);
        avatarIconService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
