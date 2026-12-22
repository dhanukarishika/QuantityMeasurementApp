package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.persistence.QuantityMeasurementJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = QuantityMeasurementApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuantitySpringIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired QuantityMeasurementJpaRepository repository;

    private static final String BODY = """
        {"thisQuantityDTO":{"value":1.0,"unit":"FEET","measurementType":"LengthUnit"},
         "thatQuantityDTO":{"value":12.0,"unit":"INCHES","measurementType":"LengthUnit"}}
        """;

    @BeforeEach void clean() { repository.deleteAll(); }

    @Test void applicationContextLoads() {
        assertNotNull(mvc);
    }

    @Test void comparisonIsPersistedViaJpa() throws Exception {
        mvc.perform(post("/api/v1/quantities/compare")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk()).andExpect(jsonPath("$.resultString").value("true"));
        assertEquals(1,repository.count());
        mvc.perform(get("/api/v1/quantities/history/operation/COMPARE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].operation").value("COMPARE"));
    }

    @Test void conversionWorksWithProvidedTarget() throws Exception {
        mvc.perform(post("/api/v1/quantities/convert?targetUnit=INCHES")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"thisQuantityDTO\":{\"value\":1,\"unit\":\"FEET\",\"measurementType\":\"LengthUnit\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.resultValue").value(12.0));
    }

    @Test void crossUnitAdditionWorks() throws Exception {
        mvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk()).andExpect(jsonPath("$.resultValue").value(2.0));
    }

    @Test void subtractAndDivideWork() throws Exception {
        mvc.perform(post("/api/v1/quantities/subtract")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk()).andExpect(jsonPath("$.resultValue").value(0.0));
        mvc.perform(post("/api/v1/quantities/divide")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk()).andExpect(jsonPath("$.resultValue").value(1.0));
    }

    @Test void invalidUnitReturns400AndAudited() throws Exception {
        mvc.perform(post("/api/v1/quantities/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY.replace("INCHES","BAD_UNIT")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value(true));
        assertEquals(1,repository.findByErrorTrueOrderByCreatedAtAsc().size());
    }

    @Test void temperatureAdditionReturns400() throws Exception {
        String temperatures = """
            {"thisQuantityDTO":{"value":100,"unit":"CELSIUS","measurementType":"TEMPERATURE"},
            "thatQuantityDTO":{"value":50,"unit":"CELSIUS","measurementType":"TEMPERATURE"}}
            """;
        mvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON).content(temperatures))
                .andExpect(status().isBadRequest());
    }

    @Test void actuatorHealthReportsUp() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test void swaggerDocumentAvailable() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/quantities/compare']").exists());
    }

    @Test void xmlContentNegotiationWorks() throws Exception {
        mvc.perform(post("/api/v1/quantities/compare").contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_XML).content(BODY))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));
    }

    @Test void historyByMeasurementTypeUsesJpaQuery() throws Exception {
        mvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/quantities/history/type/LengthUnit"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].thisUnit").value("FEET"));
    }

    @Test void countsTrackRecords() throws Exception {
        mvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/quantities/count/ADD"))
                .andExpect(status().isOk()).andExpect(content().string("1"));
    }

    @Test void invalidPayloadValidationReturns400() throws Exception {
        mvc.perform(post("/api/v1/quantities/add").contentType(MediaType.APPLICATION_JSON)
                .content("{\"thisQuantityDTO\":{\"value\":1,\"unit\":\"\"}}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
    }
}
