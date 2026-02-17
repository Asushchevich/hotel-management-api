package com.example.hotel.dto;

import com.example.hotel.entity.embedded.Address;
import com.example.hotel.entity.embedded.ArrivalTime;
import com.example.hotel.entity.embedded.Contacts;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateHotelDto(

        @NotBlank
        String name,

        String description,

        @NotBlank
        String brand,

        @NotNull
        Address address,

        @NotNull
        Contacts contacts,

        ArrivalTime arrivalTime

) {
}