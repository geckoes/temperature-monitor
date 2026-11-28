package dev.filippotaiuti.temperature.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.filippotaiuti.temperature.dto.PagedResponse;
import dev.filippotaiuti.temperature.dto.QuarantinedMeasurementView;
import dev.filippotaiuti.temperature.mapper.QuarantinedMeasurementResponseMapper;
import dev.filippotaiuti.temperature.service.QuarantinedMeasurementService;

@RestController
@RequestMapping("/api/quarantined-measurements")
public class QuarantinedMeasurementController {

    private final QuarantinedMeasurementService service;

    private final QuarantinedMeasurementResponseMapper mapper;

    public QuarantinedMeasurementController(
        QuarantinedMeasurementService service,
        QuarantinedMeasurementResponseMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public PagedResponse<QuarantinedMeasurementView> getMeasurements(
        @PageableDefault(page = 0, size = 50) Pageable pageable) {
        return mapper.toPagedResponse(service.findAll(pageable));
    }

}
