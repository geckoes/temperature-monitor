package dev.filippotaiuti.temperature.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import dev.filippotaiuti.temperature.entity.QuarantinedMeasurement;
import dev.filippotaiuti.temperature.entity.QuarantinedReason;
import dev.filippotaiuti.temperature.entity.TemperatureUnit;

public record QuarantinedMeasurementView(
    BigDecimal temperature,
    TemperatureUnit unit,
    String sensorId,
    String terminalId,
    QuarantinedReason reason,
    OffsetDateTime measuredAt) {

    public static QuarantinedMeasurementView from(QuarantinedMeasurement quarantined) {
        return new QuarantinedMeasurementView(
            quarantined.getTemperature(),
            quarantined.getUnit(),
            quarantined.getSensorId(),
            quarantined.getTerminalId(),
            quarantined.getReason(),
            quarantined.getMeasuredAt());
    }

}
