package dev.filippotaiuti.temperature.mapper;

import java.util.List;

import org.springframework.data.domain.Page;

import dev.filippotaiuti.temperature.dto.PagedResponse;
import dev.filippotaiuti.temperature.dto.QuarantinedMeasurementView;
import dev.filippotaiuti.temperature.entity.QuarantinedMeasurement;
import org.springframework.stereotype.Component;

@Component
public class QuarantinedMeasurementResponseMapper {
    public PagedResponse<QuarantinedMeasurementView> toPagedResponse(
        Page<QuarantinedMeasurement> page) {
        List<QuarantinedMeasurementView> content = page.getContent()
            .stream()
            .map(QuarantinedMeasurementView::from)
            .toList();

        return new PagedResponse<>(
            content,
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages());
    }

}