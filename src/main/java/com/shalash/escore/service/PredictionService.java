package com.shalash.escore.service;

import com.shalash.escore.domain.Prediction;
import com.shalash.escore.repository.PredictionRepository;
import com.shalash.escore.service.dto.PredictionDTO;
import com.shalash.escore.service.mapper.PredictionMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.Prediction}.
 */
@Service
@Transactional
public class PredictionService {

    private static final Logger LOG = LoggerFactory.getLogger(PredictionService.class);

    private final PredictionRepository predictionRepository;

    private final PredictionMapper predictionMapper;

    public PredictionService(PredictionRepository predictionRepository, PredictionMapper predictionMapper) {
        this.predictionRepository = predictionRepository;
        this.predictionMapper = predictionMapper;
    }

    /**
     * Save a prediction.
     *
     * @param predictionDTO the entity to save.
     * @return the persisted entity.
     */
    public PredictionDTO save(PredictionDTO predictionDTO) {
        LOG.debug("Request to save Prediction : {}", predictionDTO);
        Prediction prediction = predictionMapper.toEntity(predictionDTO);
        prediction = predictionRepository.save(prediction);
        return predictionMapper.toDto(prediction);
    }

    /**
     * Update a prediction.
     *
     * @param predictionDTO the entity to save.
     * @return the persisted entity.
     */
    public PredictionDTO update(PredictionDTO predictionDTO) {
        LOG.debug("Request to update Prediction : {}", predictionDTO);
        Prediction prediction = predictionMapper.toEntity(predictionDTO);
        prediction = predictionRepository.save(prediction);
        return predictionMapper.toDto(prediction);
    }

    /**
     * Partially update a prediction.
     *
     * @param predictionDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PredictionDTO> partialUpdate(PredictionDTO predictionDTO) {
        LOG.debug("Request to partially update Prediction : {}", predictionDTO);

        return predictionRepository
            .findById(predictionDTO.getId())
            .map(existingPrediction -> {
                predictionMapper.partialUpdate(existingPrediction, predictionDTO);

                return existingPrediction;
            })
            .map(predictionRepository::save)
            .map(predictionMapper::toDto);
    }

    /**
     * Get one prediction by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PredictionDTO> findOne(Long id) {
        LOG.debug("Request to get Prediction : {}", id);
        return predictionRepository.findById(id).map(predictionMapper::toDto);
    }

    /**
     * Delete the prediction by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Prediction : {}", id);
        predictionRepository.deleteById(id);
    }
}
