package ru.itis.weatherapp.controller.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record NewCityPayload(
        @NotBlank
        @Size(max = 255)
        String city,

        @NotBlank
        @Size(max = 255)
        String country,

        @NotNull
        @DecimalMin("-90.000")
        @DecimalMax("90.000")
        BigDecimal latitude,

        @NotNull
        @DecimalMin("-180.000")
        @DecimalMax("180.000")
        BigDecimal longitude

) {
}
