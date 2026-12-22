package dev.filippotaiuti.temperature.entity;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

public class SensorTest {

    @Test
    void testCreatedAtMustNotBeNull() {
        // Act + Assert
        assertThrows(NullPointerException.class, () -> {
            new Sensor(
                "sensor-001",
                "terminal-A",
                "Temperature Sensor A",
                null);
        });
    }
}