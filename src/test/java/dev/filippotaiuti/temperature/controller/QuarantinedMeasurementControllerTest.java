package dev.filippotaiuti.temperature.controller;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    private static final int MAX_PAGE_SIZE = 1000;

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
            OffsetDateTime.parse("2026-11-28T08:00:00+02:00"),
            QuarantinedReason.TERMINAL_NOT_ASSIGNED,
            OffsetDateTime.parse("2026-11-28T08:02:00+02:00"));

        QuarantinedMeasurement second = new QuarantinedMeasurement(
            new BigDecimal("27.0"),
            TemperatureUnit.CELSIUS,
            "sensor-unknown",
            "terminal-B",
            OffsetDateTime.parse("2026-11-28T10:00:00+02:00"),
            QuarantinedReason.UNKNOWN_SENSOR,
            OffsetDateTime.parse("2026-11-28T10:02:00+02:00"));

        Pageable expectedPageable = PageRequest.of(
            0,
            50,
            Sort.by(
                Sort.Order.desc("receivedAt"),
                Sort.Order.desc("id")));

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
            .andExpect(jsonPath("$.content[0].measuredAt").value("2026-11-28T08:00:00+02:00"))
            .andExpect(jsonPath("$.content[1].temperature").value(27.0))
            .andExpect(jsonPath("$.content[1].unit").value("CELSIUS"))
            .andExpect(jsonPath("$.content[1].sensorId").value("sensor-unknown"))
            .andExpect(jsonPath("$.content[1].terminalId").value("terminal-B"))
            .andExpect(jsonPath("$.content[1].reason").value("UNKNOWN_SENSOR"))
            .andExpect(jsonPath("$.content[1].measuredAt").value("2026-11-28T10:00:00+02:00"));
        // Verify
        verify(service).findAll(expectedPageable);
    }

    @Test
    void testRejectSizeAboveMaximum() throws Exception {
        // Arrange
        int size = MAX_PAGE_SIZE + 1;

        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements")
            .param("size", String.valueOf(size)))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("PAGE_SIZE_TOO_LARGE"))
            .andExpect(jsonPath("$.detail").value("size must not be greater than " + MAX_PAGE_SIZE));

        // Verify
        verifyNoInteractions(service);
    }

    @Test
    void testAcceptMaximumSize() throws Exception {
        // Arrange
        QuarantinedMeasurement quarantined = new QuarantinedMeasurement(
            new BigDecimal("27.5"),
            TemperatureUnit.CELSIUS,
            "sensor-001",
            "terminal-unknown",
            OffsetDateTime.now(),
            QuarantinedReason.TERMINAL_NOT_ASSIGNED,
            OffsetDateTime.parse("2026-11-28T08:00:00+02:00"));

        Pageable expectedPageable = PageRequest.of(
            0,
            MAX_PAGE_SIZE,
            Sort.by(
                Sort.Order.desc("receivedAt"),
                Sort.Order.desc("id")));

        Page<QuarantinedMeasurement> measurementsPage = new PageImpl<>(
            List.of(quarantined),
            expectedPageable,
            1);

        when(service.findAll(expectedPageable))
            .thenReturn(measurementsPage);

        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements")
            .param("size", String.valueOf(MAX_PAGE_SIZE)))
            .andExpect(status().isOk());

        // Verify
        verify(service).findAll(expectedPageable);
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1 })
    void testRejectNonPositiveSize(int size) throws Exception {
        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements")
            .param("size", String.valueOf(size)))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
            .andExpect(jsonPath("$.detail").value("Invalid value for parameter 'size'"));

        // Verify
        verifyNoInteractions(service);
    }

    @Test
    void testNegativePage() throws Exception {
        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements")
            .param("page", "-1"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
            .andExpect(jsonPath("$.detail").value("Invalid value for parameter 'page'"));

        // Verify
        verifyNoInteractions(service);
    }

    @Test
    void testGetQuarantinedMeasurementsWithPageAndSize() throws Exception {
        // Arrange
        QuarantinedMeasurement quarantined = new QuarantinedMeasurement(
            new BigDecimal("27.5"),
            TemperatureUnit.CELSIUS,
            "sensor-001",
            "terminal-unknown",
            OffsetDateTime.now(),
            QuarantinedReason.TERMINAL_NOT_ASSIGNED,
            OffsetDateTime.parse("2026-11-28T08:00:00+02:00"));

        Pageable expectedPageable = PageRequest.of(
            2,
            25,
            Sort.by(
                Sort.Order.desc("receivedAt"),
                Sort.Order.desc("id")));

        Page<QuarantinedMeasurement> measurementsPage = new PageImpl<>(
            List.of(quarantined),
            expectedPageable,
            51);

        when(service.findAll(any()))
            .thenReturn(measurementsPage);

        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements")
            .param("page", "2")
            .param("size", "25"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.page").value(2))
            .andExpect(jsonPath("$.size").value(25))
            .andExpect(jsonPath("$.totalElements").value(51))
            .andExpect(jsonPath("$.totalPages").value(3));

        // Verify
        verify(service).findAll(expectedPageable);
    }

    @Test
    void testGetQuarantinedMeasurementsWithInvalidPageParameter() throws Exception {
        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements")
            .param("page", "abc"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
            .andExpect(jsonPath("$.detail").value("Invalid value for parameter 'page'"));

        // Verify
        verifyNoInteractions(service);
    }

    @Test
    void testGetQuarantinedMeasurementsWithInvalidSizeParameter() throws Exception {
        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements")
            .param("size", "abc"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
            .andExpect(jsonPath("$.detail").value("Invalid value for parameter 'size'"));

        // Verify
        verifyNoInteractions(service);
    }

    @Test
    void testRejectSortByUnsupportedProperty() throws Exception {
        // Act + Assert
        mockMvc.perform(get("/api/quarantined-measurements")
            .param("sort", "foo"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("UNSUPPORTED_SORT_PROPERTY"))
            .andExpect(jsonPath("$.detail").value("Sorting by foo is not allowed"));

        // Verify
        verifyNoInteractions(service);
    }

}
