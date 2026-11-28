package dev.filippotaiuti.temperature.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import dev.filippotaiuti.temperature.entity.QuarantinedMeasurement;
import dev.filippotaiuti.temperature.entity.QuarantinedReason;
import dev.filippotaiuti.temperature.entity.TemperatureUnit;
import dev.filippotaiuti.temperature.repository.QuarantinedMeasurementRepository;

@ExtendWith(MockitoExtension.class)
class QuarantinedMeasurementServiceTest {

    @Mock
    private QuarantinedMeasurementRepository repository;

    @InjectMocks
    private QuarantinedMeasurementService service;

    @Test
    void testFindAllMeasurements() {
        // Arrange
        QuarantinedMeasurement first = new QuarantinedMeasurement(
            new BigDecimal("27.5"),
            TemperatureUnit.CELSIUS,
            "sensor-001",
            "terminal-unknown",
            OffsetDateTime.now(),
            QuarantinedReason.TERMINAL_NOT_ASSIGNED,
            OffsetDateTime.parse("2026-11-28T08:00:00+02:00"));

        QuarantinedMeasurement second = new QuarantinedMeasurement(
            new BigDecimal("27.0"),
            TemperatureUnit.CELSIUS,
            "sensor-unknown",
            "terminal-B",
            OffsetDateTime.now(),
            QuarantinedReason.UNKNOWN_SENSOR,
            OffsetDateTime.parse("2026-11-28T10:00:00+02:00"));

        List<QuarantinedMeasurement> measurements = List.of(first, second);

        Pageable expectedPageable = PageRequest.of(
            0,
            50);

        Page<QuarantinedMeasurement> measurementsPage = new PageImpl<>(measurements, expectedPageable,
            measurements.size());

        when(repository.findAll(expectedPageable)).thenReturn(measurementsPage);

        // Act
        Page<QuarantinedMeasurement> result = service.findAll(expectedPageable);

        // Assert
        assertEquals(measurementsPage.getContent(), result.getContent());
        assertEquals(measurementsPage.getNumber(), result.getNumber());
        assertEquals(measurementsPage.getSize(), result.getSize());
        assertEquals(measurementsPage.getNumberOfElements(), result.getNumberOfElements());
        assertEquals(measurementsPage.getTotalElements(), result.getTotalElements());
        assertEquals(measurementsPage.getTotalPages(), result.getTotalPages());

        // Verify
        verify(repository).findAll(expectedPageable);
    }

}
