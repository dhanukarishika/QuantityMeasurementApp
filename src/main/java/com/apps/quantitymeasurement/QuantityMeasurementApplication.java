package com.apps.quantitymeasurement;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** UC17 Spring Boot entry point. Existing QuantityMeasurementApp remains for legacy tests. */
@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Quantity Measurement API", version = "v1",
        description = "Length, weight, volume and temperature operations with JPA history"))
public class QuantityMeasurementApplication {
    public static void main(String[] args) {
        SpringApplication.run(QuantityMeasurementApplication.class, args);
    }
}
