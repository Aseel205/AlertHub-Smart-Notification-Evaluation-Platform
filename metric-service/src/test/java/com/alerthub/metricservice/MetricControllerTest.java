package com.alerthub.metricservice;

import com.alerthub.metricservice.controller.MetricController;
import com.alerthub.metricservice.dto.ApiResponse;
import com.alerthub.metricservice.dto.CreateMetricRequest;
import com.alerthub.metricservice.model.Metric;
import com.alerthub.metricservice.service.MetricService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MetricControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MetricService metricService;

    @InjectMocks
    private MetricController metricController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(metricController)
                .build();
    }

    // ============================
    // POST /metrics
    // ============================
    @Test
    void createMetric_success() throws Exception {

        Metric metric = new Metric();
        metric.setId(1L);

        when(metricService.createMetric(eq(1001), any(CreateMetricRequest.class)))
                .thenReturn(metric);

        CreateMetricRequest request = new CreateMetricRequest(
                "bug_10_12",
                "bug",
                10,
                12
        );

        mockMvc.perform(post("/metrics")
                        .header("X-User-Id", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    // ============================
    // GET /metrics
    // ============================
    @Test
    void getAllMetrics_success() throws Exception {

        when(metricService.getAllMetrics())
                .thenReturn(List.of(new Metric(), new Metric()));

        mockMvc.perform(get("/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // ============================
    // GET /metrics/{id}
    // ============================
    @Test
    void getMetricById_success() throws Exception {

        Metric metric = new Metric();
        metric.setId(5L);

        when(metricService.getMetricById(5L))
                .thenReturn(metric);

        mockMvc.perform(get("/metrics/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
    }

    // ============================
    // DELETE /metrics/{id}
    // ============================
    @Test
    void deleteMetric_success() throws Exception {

        doNothing().when(metricService).deleteMetric(3L);

        mockMvc.perform(delete("/metrics/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Metric deleted successfully"));
    }
}
