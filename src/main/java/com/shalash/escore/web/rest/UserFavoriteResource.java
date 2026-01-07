package com.shalash.escore.web.rest;

import com.shalash.escore.repository.UserFavoriteRepository;
import com.shalash.escore.service.UserFavoriteQueryService;
import com.shalash.escore.service.UserFavoriteService;
import com.shalash.escore.service.criteria.UserFavoriteCriteria;
import com.shalash.escore.service.dto.UserFavoriteDTO;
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
 * REST controller for managing {@link com.shalash.escore.domain.UserFavorite}.
 */
@RestController
@RequestMapping("/api/user-favorites")
public class UserFavoriteResource {

    private static final Logger LOG = LoggerFactory.getLogger(UserFavoriteResource.class);

    private static final String ENTITY_NAME = "userFavorite";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final UserFavoriteService userFavoriteService;

    private final UserFavoriteRepository userFavoriteRepository;

    private final UserFavoriteQueryService userFavoriteQueryService;

    public UserFavoriteResource(
        UserFavoriteService userFavoriteService,
        UserFavoriteRepository userFavoriteRepository,
        UserFavoriteQueryService userFavoriteQueryService
    ) {
        this.userFavoriteService = userFavoriteService;
        this.userFavoriteRepository = userFavoriteRepository;
        this.userFavoriteQueryService = userFavoriteQueryService;
    }

    /**
     * {@code POST  /user-favorites} : Create a new userFavorite.
     *
     * @param userFavoriteDTO the userFavoriteDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new userFavoriteDTO, or with status {@code 400 (Bad Request)} if the userFavorite has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<UserFavoriteDTO> createUserFavorite(@Valid @RequestBody UserFavoriteDTO userFavoriteDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save UserFavorite : {}", userFavoriteDTO);
        if (userFavoriteDTO.getId() != null) {
            throw new BadRequestAlertException("A new userFavorite cannot already have an ID", ENTITY_NAME, "idexists");
        }
        userFavoriteDTO = userFavoriteService.save(userFavoriteDTO);
        return ResponseEntity.created(new URI("/api/user-favorites/" + userFavoriteDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, userFavoriteDTO.getId().toString()))
            .body(userFavoriteDTO);
    }

    /**
     * {@code PUT  /user-favorites/:id} : Updates an existing userFavorite.
     *
     * @param id the id of the userFavoriteDTO to save.
     * @param userFavoriteDTO the userFavoriteDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated userFavoriteDTO,
     * or with status {@code 400 (Bad Request)} if the userFavoriteDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the userFavoriteDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserFavoriteDTO> updateUserFavorite(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody UserFavoriteDTO userFavoriteDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update UserFavorite : {}, {}", id, userFavoriteDTO);
        if (userFavoriteDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userFavoriteDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!userFavoriteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        userFavoriteDTO = userFavoriteService.update(userFavoriteDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, userFavoriteDTO.getId().toString()))
            .body(userFavoriteDTO);
    }

    /**
     * {@code PATCH  /user-favorites/:id} : Partial updates given fields of an existing userFavorite, field will ignore if it is null
     *
     * @param id the id of the userFavoriteDTO to save.
     * @param userFavoriteDTO the userFavoriteDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated userFavoriteDTO,
     * or with status {@code 400 (Bad Request)} if the userFavoriteDTO is not valid,
     * or with status {@code 404 (Not Found)} if the userFavoriteDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the userFavoriteDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<UserFavoriteDTO> partialUpdateUserFavorite(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody UserFavoriteDTO userFavoriteDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update UserFavorite partially : {}, {}", id, userFavoriteDTO);
        if (userFavoriteDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userFavoriteDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!userFavoriteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<UserFavoriteDTO> result = userFavoriteService.partialUpdate(userFavoriteDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, userFavoriteDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /user-favorites} : get all the userFavorites.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of userFavorites in body.
     */
    @GetMapping("")
    public ResponseEntity<List<UserFavoriteDTO>> getAllUserFavorites(
        UserFavoriteCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get UserFavorites by criteria: {}", criteria);

        Page<UserFavoriteDTO> page = userFavoriteQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /user-favorites/count} : count all the userFavorites.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countUserFavorites(UserFavoriteCriteria criteria) {
        LOG.debug("REST request to count UserFavorites by criteria: {}", criteria);
        return ResponseEntity.ok().body(userFavoriteQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /user-favorites/:id} : get the "id" userFavorite.
     *
     * @param id the id of the userFavoriteDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the userFavoriteDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserFavoriteDTO> getUserFavorite(@PathVariable("id") Long id) {
        LOG.debug("REST request to get UserFavorite : {}", id);
        Optional<UserFavoriteDTO> userFavoriteDTO = userFavoriteService.findOne(id);
        return ResponseUtil.wrapOrNotFound(userFavoriteDTO);
    }

    /**
     * {@code DELETE  /user-favorites/:id} : delete the "id" userFavorite.
     *
     * @param id the id of the userFavoriteDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserFavorite(@PathVariable("id") Long id, @RequestHeader("fcm-token") String fcmToken) {
        LOG.debug("REST request to delete UserFavorite : {}", id);
        userFavoriteService.delete(id, fcmToken);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code POST  /user-favorites/register-token} : Register a new FCM token to all current user's favorite topics.
     *
     * @param fcmToken the new FCM token from client (header: fcm-token)
     * @return the {@link ResponseEntity} with status {@code 200 (OK)}.
     */
    @PostMapping("/register-token")
    public ResponseEntity<Void> registerNewFcmToken(@RequestHeader("fcm-token") String fcmToken) {
        LOG.debug("REST request to register new FCM token for current user");
        UserFavoriteDTO dto = new UserFavoriteDTO();
        dto.setFcmToken(fcmToken);
        userFavoriteService.registerNewToken(dto);
        return ResponseEntity.ok().build();
    }
}
