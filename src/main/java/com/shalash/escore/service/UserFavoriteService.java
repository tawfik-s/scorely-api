package com.shalash.escore.service;

import com.shalash.escore.domain.UserFavorite;
import com.shalash.escore.domain.enumeration.FavoriteType;
import com.shalash.escore.notification.ClientSubscriptionRequest;
import com.shalash.escore.notification.FCMService;
import com.shalash.escore.repository.UserFavoriteRepository;
import com.shalash.escore.service.dto.UserFavoriteDTO;
import com.shalash.escore.service.mapper.UserFavoriteMapper;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.UserFavorite}.
 */
@Service
@Transactional
@Slf4j
public class UserFavoriteService {

    private static final Logger LOG = LoggerFactory.getLogger(UserFavoriteService.class);

    private final UserFavoriteRepository userFavoriteRepository;

    private final UserFavoriteMapper userFavoriteMapper;

    private final FCMService fcmService;

    public UserFavoriteService(
        UserFavoriteRepository userFavoriteRepository,
        UserFavoriteMapper userFavoriteMapper,
        FCMService fcmService
    ) {
        this.userFavoriteRepository = userFavoriteRepository;
        this.userFavoriteMapper = userFavoriteMapper;
        this.fcmService = fcmService;
    }

    /**
     * Save a userFavorite.
     *
     * @param userFavoriteDTO the entity to save.
     * @return the persisted entity.
     */
    public UserFavoriteDTO save(UserFavoriteDTO userFavoriteDTO) {
        LOG.debug("Request to save UserFavorite : {}", userFavoriteDTO);
        UserFavorite userFavorite = userFavoriteMapper.toEntity(userFavoriteDTO);
        userFavorite = userFavoriteRepository.save(userFavorite);
        try {
            fcmService.subscribeClientToTopic(
                ClientSubscriptionRequest.builder()
                    .token(userFavoriteDTO.getFcmToken())
                    .topic(userFavorite.getFavoriteType() + "_" + userFavorite.getEntityId())
                    .build()
            );
        } catch (Exception e) {
            log.error("Failed to subscribe to topic: " + e.getMessage());
        }
        return userFavoriteMapper.toDto(userFavorite);
    }

    /**
     * Save a userFavorite.
     * @param userFavoriteDTO the entity to unsubscribe and delete
     * @return the persisted entity.
     */
    public void registerNewToken(UserFavoriteDTO userFavoriteDTO) {
        LOG.debug("Request to register new FCM token for current user");
        if (userFavoriteDTO == null || userFavoriteDTO.getFcmToken() == null || userFavoriteDTO.getFcmToken().isBlank()) {
            log.warn("No FCM token provided when attempting to register new token");
            return;
        }
        String token = userFavoriteDTO.getFcmToken().trim();
        List<UserFavorite> favorites = userFavoriteRepository.findByUserIsCurrentUser();
        for (UserFavorite uf : favorites) {
            String topic = uf.getFavoriteType() + "_" + uf.getEntityId();
            try {
                fcmService.subscribeClientToTopic(ClientSubscriptionRequest.builder().token(token).topic(topic).build());
            } catch (Exception e) {
                log.error("Failed to subscribe new token to topic {}: {}", topic, e.getMessage());
            }
        }
    }

    /**
     * Update a userFavorite.
     *
     * @param userFavoriteDTO the entity to save.
     * @return the persisted entity.
     */
    public UserFavoriteDTO update(UserFavoriteDTO userFavoriteDTO) {
        LOG.debug("Request to update UserFavorite : {}", userFavoriteDTO);
        UserFavorite userFavorite = userFavoriteMapper.toEntity(userFavoriteDTO);
        userFavorite = userFavoriteRepository.save(userFavorite);
        return userFavoriteMapper.toDto(userFavorite);
    }

    /**
     * Partially update a userFavorite.
     *
     * @param userFavoriteDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<UserFavoriteDTO> partialUpdate(UserFavoriteDTO userFavoriteDTO) {
        LOG.debug("Request to partially update UserFavorite : {}", userFavoriteDTO);

        return userFavoriteRepository
            .findById(userFavoriteDTO.getId())
            .map(existingUserFavorite -> {
                userFavoriteMapper.partialUpdate(existingUserFavorite, userFavoriteDTO);

                return existingUserFavorite;
            })
            .map(userFavoriteRepository::save)
            .map(userFavoriteMapper::toDto);
    }

    /**
     * Get one userFavorite by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<UserFavoriteDTO> findOne(Long id) {
        LOG.debug("Request to get UserFavorite : {}", id);
        return userFavoriteRepository.findById(id).map(userFavoriteMapper::toDto);
    }

    /**
     * Delete the userFavorite by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id, String fcmToken) {
        LOG.debug("Request to delete UserFavorite : {}", id);

        UserFavorite userFavorite = userFavoriteRepository.findById(id).orElseThrow();

        try {
            fcmService.unsubscribeClientFromTopic(
                ClientSubscriptionRequest.builder()
                    .token(fcmToken)
                    .topic(userFavorite.getFavoriteType() + "_" + userFavorite.getEntityId())
                    .build()
            );
        } catch (Exception e) {
            log.error("Failed to unSubscribe to topic: " + e.getMessage());
        }

        userFavoriteRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<UserFavorite> findUserSubscriptions(FavoriteType favoriteType) {
        LOG.debug("Request to get current user subscriptions by type: {}", favoriteType);
        List<UserFavorite> allForCurrentUser = userFavoriteRepository.findByUserIsCurrentUser();
        if (favoriteType == null) {
            return allForCurrentUser;
        }
        return allForCurrentUser.stream().filter(uf -> uf.getFavoriteType() == favoriteType).collect(java.util.stream.Collectors.toList());
    }
}
