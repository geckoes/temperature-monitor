package dev.filippotaiuti.temperature.controller;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.filippotaiuti.temperature.entity.QuarantinedMeasurement;
import dev.filippotaiuti.temperature.entity.QuarantinedReason;
import dev.filippotaiuti.temperature.entity.TemperatureUnit;
import dev.filippotaiuti.temperature.mapper.QuarantinedMeasurementResponseMapper;
import dev.filippotaiuti.temperature.service.QuarantinedMeasurementService;
import dev.filippotaiuti.temperature.validation.PaginationParameterValidator;

@Import({
        QuarantinedMeasurementResponseMapper.class,
        PaginationParameterValidator.class
})
@WebMvcTest(QuarantinedMeasurementController.class)
class QuarantinedMeasurementControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuarantinedMeasurementService service;

    @Test
    void testGetQuarantinedMeasurements() throws Exception {
        // Arrange
        when(service.findAll(any(Pageable.class))).thenReturn(Page.empty());

        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content").isEmpty())
            .andExpect(jsonPath("$.totalElements").value(0));

        // Verify
        verify(service).findAll(any(Pageable.class));
    }

    @Test
    void testGetQuarantinedMeasurementsWithoutParams() throws Exception {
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

        Pageable expectedPageable = PageRequest.of(
            0,
            50);

        List<QuarantinedMeasurement> quarantened = List.of(first, second);

        Page<QuarantinedMeasurement> measurementPage = new PageImpl<>(
            quarantened,
            expectedPageable,
            quarantened.size());

        when(service.findAll(expectedPageable)).thenReturn(measurementPage);

        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.content[0].temperature").value(27.5))
            .andExpect(jsonPath("$.content[0].unit").value("CELSIUS"))
            .andExpect(jsonPath("$.content[0].sensorId").value("sensor-001"))
            .andExpect(jsonPath("$.content[0].terminalId").value("terminal-unknown"))
            .andExpect(jsonPath("$.content[0].reason").value("TERMINAL_NOT_ASSIGNED"))
            .andExpect(jsonPath("$.content[1].temperature").value(27.0))
            .andExpect(jsonPath("$.content[1].unit").value("CELSIUS"))
            .andExpect(jsonPath("$.content[1].sensorId").value("sensor-unknown"))
            .andExpect(jsonPath("$.content[1].terminalId").value("terminal-B"))
            .andExpect(jsonPath("$.content[1].reason").value("UNKNOWN_SENSOR"));
        // Verify
        verify(service).findAll(expectedPageable);
    }

}
