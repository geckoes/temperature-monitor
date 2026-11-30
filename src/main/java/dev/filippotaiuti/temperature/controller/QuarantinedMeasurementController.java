package dev.filippotaiuti.temperature.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.filippotaiuti.temperature.dto.PagedResponse;
import dev.filippotaiuti.temperature.dto.QuarantinedMeasurementView;
import dev.filippotaiuti.temperature.exception.UnsupportedSortPropertyException;
import dev.filippotaiuti.temperature.mapper.QuarantinedMeasurementResponseMapper;
import dev.filippotaiuti.temperature.service.QuarantinedMeasurementService;
import dev.filippotaiuti.temperature.validation.PaginationParameterValidator;

@RestController
@RequestMapping("/api/quarantined-measurements")
public class QuarantinedMeasurementController {

    private final QuarantinedMeasurementService service;

    private final QuarantinedMeasurementResponseMapper mapper;

    private final PaginationParameterValidator paginationParameterValidator;

    public QuarantinedMeasurementController(
        QuarantinedMeasurementService service,
        QuarantinedMeasurementResponseMapper mapper, PaginationParameterValidator paginationParameterValidator) {
        this.service = service;
        this.mapper = mapper;
        this.paginationParameterValidator = paginationParameterValidator;
    }

    @GetMapping
    public PagedResponse<QuarantinedMeasurementView> getQuarantinedMeasurements(
        @RequestParam(required = false, name = "page") String rawPage,
        @RequestParam(required = false, name = "size") String rawSize,
        @SortDefault.SortDefaults({
                @SortDefault(sort = "receivedAt", direction = Sort.Direction.DESC),
                @SortDefault(sort = "id", direction = Sort.Direction.DESC)
        }) @PageableDefault(page = 0, size = 50) Pageable pageable) {

        paginationParameterValidator.validate(rawPage, rawSize);

        Sort sort = pageable.getSort();
        sort.forEach(order -> {
            if (!order.getProperty().equals("receivedAt") && !order.getProperty().equals("id"))
                throw new UnsupportedSortPropertyException(order.getProperty());
        });

        return mapper.toPagedResponse(service.findAll(pageable));
    }

}
