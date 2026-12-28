package com.apps.quantitymeasurement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** UC18 verifies that Spring Boot serves the web interface and its REST dependencies. */
@SpringBootTest(classes = QuantityMeasurementApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuantityWebUiTest {
    @Autowired
    MockMvc mvc;

    @Test void homepageServesWebUi() throws Exception {
        mvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Measurement calculator")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Recent calculations")));
    }

    @Test void homepageRootForwardsToIndex() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
    }

    @Test void stylesheetIsServed() throws Exception {
        mvc.perform(get("/css/quantity-lab.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(".calculator-panel")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("@media")));
    }

    @Test void javascriptClientIsServed() throws Exception {
        mvc.perform(get("/js/quantity-lab.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/api/v1/quantities")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("refreshHistory")));
    }

    @Test void homepageHasAccessibilityLandmarks() throws Exception {
        mvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("aria-live=\"polite\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<main>")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<form id=\"measurement-form\"")));
    }

    @Test void homepageHasNoThirdPartyFrontendDependency() throws Exception {
        mvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("cdn.jsdelivr.net"))))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/js/quantity-lab.js")));
    }

    @Test void apiHealthStillWorks() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test void restHistoryEndpointStillExists() throws Exception {
        mvc.perform(get("/api/v1/quantities/history"))
                .andExpect(status().isOk());
    }
}
