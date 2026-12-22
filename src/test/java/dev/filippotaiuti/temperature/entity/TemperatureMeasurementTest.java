package dev.filippotaiuti.temperature.entity;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

public class TemperatureMeasurementTest {

    @Test
    void testCreatedAtMustNotBeNull() {
        // Act + Assert
        assertThrows(NullPointerException.class, () -> {
            new TemperatureMeasurement(
                new BigDecimal("23.5"),
                TemperatureUnit.CELSIUS,
                OffsetDateTime.now(),
                "sensor-001",
                "terminal-A",
                null);
        });
    }
}