package com.shalash.escore.service;

import com.shalash.escore.domain.UserFavorite;
import com.shalash.escore.domain.enumeration.FavoriteType;
import com.shalash.escore.repository.UserFavoriteRepository;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.dto.TeamDTO;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Utility service to enrich DTO lists with subscription information for the current user.
 * Centralizes duplicate code across resources.
 */
@Service
public class SubscriptionUtilService {

    private final UserFavoriteService userFavoriteService;
    private final UserFavoriteRepository userFavoriteRepository;

    public SubscriptionUtilService(UserFavoriteService userFavoriteService, UserFavoriteRepository userFavoriteRepository) {
        this.userFavoriteService = userFavoriteService;
        this.userFavoriteRepository = userFavoriteRepository;
    }

    /**
     * Enriches the provided list of DTOs by setting their subscribed flag based on the current user's subscriptions.
     *
     * @param content the list of DTOs to enrich
     * @param type the FavoriteType to look up
     * @param idExtractor function to extract the entity id from the DTO
     * @param subscribedSetter consumer to set the subscribed flag on the DTO
     * @param <T> the DTO type
     */
    public <T> void enrichSubscribedFlag(
        List<T> content,
        FavoriteType type,
        Function<T, Long> idExtractor,
        BiConsumer<T, Boolean> subscribedSetter
    ) {
        if (content == null || content.isEmpty()) {
            return;
        }
        List<UserFavorite> userFavorites = userFavoriteService.findUserSubscriptions(type);
        Set<Long> userFavoritesSet = userFavorites.stream().map(UserFavorite::getEntityId).collect(Collectors.toSet());
        content.forEach(dto -> subscribedSetter.accept(dto, userFavoritesSet.contains(idExtractor.apply(dto))));
    }

    public <T> void enrichSubscribedFlag(
        T content,
        FavoriteType type,
        Function<T, Long> idExtractor,
        BiConsumer<T, Boolean> subscribedSetter
    ) {
        if (content == null) {
            return;
        }
        List<UserFavorite> userFavorites = userFavoriteService.findUserSubscriptions(type);
        Set<Long> userFavoritesSet = userFavorites.stream().map(UserFavorite::getEntityId).collect(Collectors.toSet());
        subscribedSetter.accept(content, userFavoritesSet.contains(idExtractor.apply(content)));
    }

    public void enrichNumberOfFollowersForTeam(TeamDTO teamDTO) {
        teamDTO.setNumberOfFollowers((int) userFavoriteRepository.countByTeam_Id(teamDTO.getId()));
    }

    public void enrichNumberOfFollowersForPlayer(PlayerDTO playerDTO) {
        playerDTO.setNumberOfFollowers((int) userFavoriteRepository.countByPlayer_Id(playerDTO.getId()));
    }
}
