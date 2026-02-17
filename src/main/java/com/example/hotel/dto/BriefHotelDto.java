package com.example.hotel.dto;

public record BriefHotelDto(
        Long id,
        String name,
        String description,
        String address,
        String phone
) {}