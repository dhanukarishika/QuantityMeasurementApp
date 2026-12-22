package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.api.QuantityMeasurementRestController;
import com.apps.quantitymeasurement.model.QuantityDTO;
import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;
import com.apps.quantitymeasurement.persistence.QuantityMeasurementJpaAdapter;
import com.apps.quantitymeasurement.service.IQuantityMeasurementService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuantityMeasurementRestController.class)
class QuantityRestControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean IQuantityMeasurementService service;
    @MockitoBean QuantityMeasurementJpaAdapter history;

    private static final String BODY = """
        {"thisQuantityDTO":{"value":1.0,"unit":"FEET","measurementType":"LengthUnit"},
         "thatQuantityDTO":{"value":12.0,"unit":"INCHES","measurementType":"LengthUnit"}}
        """;

    @Test void compareDelegatesAndReturnsJson() throws Exception {
        when(service.compare(any(QuantityDTO.class), any(QuantityDTO.class))).thenReturn(
                QuantityMeasurementEntity.comparison(
                        new QuantityDTO(1,"FEET","LENGTH"), new QuantityDTO(12,"INCHES","LENGTH"),true));
        mvc.perform(post("/api/v1/quantities/compare").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk()).andExpect(jsonPath("$.resultString").value("true"));
        verify(service).compare(any(), any());
    }

    @Test void badInputReturns400() throws Exception {
        mvc.perform(post("/api/v1/quantities/compare").contentType(MediaType.APPLICATION_JSON)
                .content("{\"thisQuantityDTO\":{\"unit\":\"FEET\"}}"))
                .andExpect(status().isBadRequest());
    }

    @Test void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/v1/quantities/compare").contentType(MediaType.APPLICATION_JSON)
                .content("{bad json")).andExpect(status().isBadRequest());
    }

    @Test void emptyHistoryReturnsArray() throws Exception {
        when(history.getMeasurementsByOperation("COMPARE")).thenReturn(java.util.List.of());
        mvc.perform(get("/api/v1/quantities/history/operation/COMPARE"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test void countsAreDelegated() throws Exception {
        when(history.countByOperation("ADD")).thenReturn(5L);
        mvc.perform(get("/api/v1/quantities/count/ADD")).andExpect(status().isOk())
                .andExpect(content().string("5"));
    }

    @Test void historyLookup404() throws Exception {
        when(history.findById("missing")).thenReturn(java.util.Optional.empty());
        mvc.perform(get("/api/v1/quantities/history/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test void convertWithoutTargetRejected() throws Exception {
        mvc.perform(post("/api/v1/quantities/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"thisQuantityDTO\":{\"value\":1,\"unit\":\"FEET\",\"measurementType\":\"LENGTH\"}}"))
                .andExpect(status().isBadRequest());
    }
}
