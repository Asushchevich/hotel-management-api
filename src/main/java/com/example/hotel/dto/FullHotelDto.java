package com.example.hotel.dto;

import com.example.hotel.entity.embedded.Address;
import com.example.hotel.entity.embedded.ArrivalTime;
import com.example.hotel.entity.embedded.Contacts;

import java.util.List;

public record FullHotelDto(
        Long id,
        String name,
        String description,
        String brand,
        Address address,
        Contacts contacts,
        ArrivalTime arrivalTime,
        List<String> amenities
) {
}