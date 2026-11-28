package dev.filippotaiuti.temperature.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import dev.filippotaiuti.temperature.entity.QuarantinedMeasurement;
import dev.filippotaiuti.temperature.repository.QuarantinedMeasurementRepository;

@Service
public class QuarantinedMeasurementService {

    private final QuarantinedMeasurementRepository repository;

    public QuarantinedMeasurementService(QuarantinedMeasurementRepository repository) {
        this.repository = repository;
    }

    public Page<QuarantinedMeasurement> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

}
