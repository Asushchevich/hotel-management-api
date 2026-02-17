package com.example.hotel.dto;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record AddAmenitiesDto(
        @JsonValue
        @NotEmpty
        List<String> amenities
) {}