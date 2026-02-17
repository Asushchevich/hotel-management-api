package com.example.hotel.controller;

import com.example.hotel.dto.*;
import com.example.hotel.service.HotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/property-view")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @Operation(summary = "Get list of all hotels with brief information")
    @GetMapping("/hotels")
    public ResponseEntity<List<BriefHotelDto>> getAllHotels() {
        return ResponseEntity.ok(hotelService.getAllHotels());
    }

    @Operation(summary = "Get detailed information about a specific hotel")
    @GetMapping("/hotels/{id}")
    public ResponseEntity<FullHotelDto> getHotelById(@PathVariable Long id) {
        return ResponseEntity.ok(hotelService.getHotelById(id));
    }

    @Operation(summary = "Search hotels by parameters")
    @GetMapping("/search")
    public ResponseEntity<List<BriefHotelDto>> searchHotels(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String amenities) {
        return ResponseEntity.ok(hotelService.searchHotels(name, brand, city, country, amenities));
    }

    @Operation(summary = "Create a new hotel")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "The hotel has been successfully created"),
            @ApiResponse(responseCode = "400", description = "Incorrect data")
    })
    @PostMapping("/hotels")
    public ResponseEntity<BriefHotelDto> createHotel(@Valid @RequestBody CreateHotelDto dto) {
        return new ResponseEntity<>(hotelService.createHotel(dto), HttpStatus.CREATED);
    }

    @Operation(summary = "Add amenities to a hotel")
    @PostMapping("/hotels/{id}/amenities")
    public ResponseEntity<Void> addAmenities(@PathVariable Long id, @Valid @RequestBody AddAmenitiesDto addAmenitiesDto) {
        hotelService.addAmenitiesToHotel(id, addAmenitiesDto);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get histogram of hotels grouped by parameter")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful retrieval of histogram"),
            @ApiResponse(responseCode = "400", description = "Invalid parameter")
    })
    @GetMapping("/histogram/{param}")
    public ResponseEntity<Map<String, Long>> getHistogram(@PathVariable String param) {
        return ResponseEntity.ok(hotelService.getHistogram(param));
    }
}