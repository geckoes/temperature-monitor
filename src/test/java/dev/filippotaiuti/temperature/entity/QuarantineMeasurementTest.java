package dev.filippotaiuti.temperature.entity;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

public class QuarantineMeasurementTest {

    @Test
    void testCreatedAtMustNotBeNull() {
        // Act + Assert
        assertThrows(NullPointerException.class, () -> {
            new QuarantinedMeasurement(
                new BigDecimal("21.5"),
                TemperatureUnit.CELSIUS,
                "sensor_unknown",
                "terminal-A",
                OffsetDateTime.parse("2026-10-21T09:00:00Z"),
                QuarantinedReason.UNKNOWN_SENSOR,
                null);
        });
    }
}