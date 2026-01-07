package com.shalash.escore.service;

import com.shalash.escore.domain.Transfer;
import com.shalash.escore.domain.enumeration.FavoriteType;
import com.shalash.escore.notification.FCMInitializer;
import com.shalash.escore.notification.FCMService;
import com.shalash.escore.notification.NotificationRequest;
import com.shalash.escore.repository.TransferRepository;
import com.shalash.escore.service.dto.TransferDTO;
import com.shalash.escore.service.mapper.TransferMapper;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.Transfer}.
 */
@Service
@Slf4j
@Transactional
public class TransferService {

    private static final Logger LOG = LoggerFactory.getLogger(TransferService.class);

    private final TransferRepository transferRepository;

    private final TransferMapper transferMapper;

    private final FCMService fcmService;

    public TransferService(TransferRepository transferRepository, TransferMapper transferMapper, FCMService fcmService) {
        this.transferRepository = transferRepository;
        this.transferMapper = transferMapper;
        this.fcmService = fcmService;
    }

    /**
     * Save a transfer.
     *
     * @param transferDTO the entity to save.
     * @return the persisted entity.
     */
    public TransferDTO save(TransferDTO transferDTO) {
        LOG.debug("Request to save Transfer : {}", transferDTO);
        Transfer transfer = transferMapper.toEntity(transferDTO);
        transfer = transferRepository.save(transfer);
        //notification logic
        try {
            if (Boolean.TRUE.equals(transferDTO.getNotify())) {
                String playerTopic = FavoriteType.PLAYER + "_" + transferDTO.getPlayer().getId();
                String teamTopic = FavoriteType.TEAM + "_" + transferDTO.getToTeam().getId();
                String teamFromTopic = FavoriteType.TEAM + "_" + transferDTO.getFromTeam().getId();

                NotificationRequest notificationRequest = NotificationRequest.builder()
                    .title("Transfer Update")
                    .body(
                        transferDTO.getPlayer().getFirstName() +
                        " transferred from " +
                        transferDTO.getFromTeam().getName() +
                        " to " +
                        transferDTO.getToTeam().getName()
                    )
                    .build();
                fcmService.sendMessageToAnyOfTopics(notificationRequest, List.of(playerTopic, teamTopic, teamFromTopic));
            }
        } catch (Exception e) {
            log.error("Error while sending transfer notification : {}", transferDTO, e);
        }

        return transferMapper.toDto(transfer);
    }

    /**
     * Update a transfer.
     *
     * @param transferDTO the entity to save.
     * @return the persisted entity.
     */
    public TransferDTO update(TransferDTO transferDTO) {
        LOG.debug("Request to update Transfer : {}", transferDTO);
        Transfer transfer = transferMapper.toEntity(transferDTO);
        transfer = transferRepository.save(transfer);
        return transferMapper.toDto(transfer);
    }

    /**
     * Partially update a transfer.
     *
     * @param transferDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<TransferDTO> partialUpdate(TransferDTO transferDTO) {
        LOG.debug("Request to partially update Transfer : {}", transferDTO);

        return transferRepository
            .findById(transferDTO.getId())
            .map(existingTransfer -> {
                transferMapper.partialUpdate(existingTransfer, transferDTO);

                return existingTransfer;
            })
            .map(transferRepository::save)
            .map(transferMapper::toDto);
    }

    /**
     * Get one transfer by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<TransferDTO> findOne(Long id) {
        LOG.debug("Request to get Transfer : {}", id);
        return transferRepository.findById(id).map(transferMapper::toDto);
    }

    /**
     * Delete the transfer by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Transfer : {}", id);
        transferRepository.deleteById(id);
    }
}
