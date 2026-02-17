package com.example.hotel.service;

import com.example.hotel.dto.AddAmenitiesDto;
import com.example.hotel.dto.BriefHotelDto;
import com.example.hotel.dto.CreateHotelDto;
import com.example.hotel.dto.FullHotelDto;
import com.example.hotel.entity.Hotel;
import com.example.hotel.entity.embedded.ArrivalTime;
import com.example.hotel.repository.HotelRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;

    @Transactional(readOnly = true)
    public List<BriefHotelDto> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(this::mapToBriefDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FullHotelDto getHotelById(Long id) {
        return hotelRepository.findById(id)
                .map(this::mapToFullDto)
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<BriefHotelDto> searchHotels(
            String name,
            String brand,
            String city,
            String country,
            String amenities) {

        Specification<Hotel> specification = buildSearchSpecification(name, brand, city, country, amenities);
        return hotelRepository.findAll(specification).stream()
                .map(this::mapToBriefDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BriefHotelDto createHotel(CreateHotelDto createHotelDto) {
        Hotel hotel = mapToEntity(createHotelDto);
        Hotel savedHotel = hotelRepository.save(hotel);
        return mapToBriefDto(savedHotel);
    }

    @Transactional
    public void addAmenitiesToHotel(Long id, AddAmenitiesDto addAmenitiesDto) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id: " + id));

        Set<String> existingAmenities = new HashSet<>(hotel.getAmenities());

        addAmenitiesDto.amenities().stream()
                .filter(Predicate.not(existingAmenities::contains))
                .forEach(hotel.getAmenities()::add);

        hotelRepository.save(hotel);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getHistogram(String param) {
        List<Object[]> results;
        switch (param.toLowerCase()) {
            case "brand" -> results = hotelRepository.countByBrand();
            case "city" -> results = hotelRepository.countByCity();
            case "country" -> results = hotelRepository.countByCountry();
            case "amenities" -> results = hotelRepository.countByAmenities();
            default -> throw new IllegalArgumentException("Invalid histogram parameter: " + param);
        }

        Map<String, Long> histogram = new LinkedHashMap<>();
        for (Object[] result : results) {
            String key = (String) result[0];
            Long count = (Long) result[1];
            histogram.put(key != null ? key : "null", count);
        }
        return histogram;
    }

    private Specification<Hotel> buildSearchSpecification(
            String name,
            String brand,
            String city,
            String country,
            String amenities) {

        Specification<Hotel> spec = Specification.where(null);

        if (name != null && !name.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        }

        if (brand != null && !brand.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("brand")), "%" + brand.toLowerCase() + "%"));
        }

        if (city != null && !city.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("address").get("city")), "%" + city.toLowerCase() + "%"));
        }

        if (country != null && !country.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("address").get("country")), "%" + country.toLowerCase() + "%"));
        }

        if (amenities != null && !amenities.isBlank()) {
            String[] amenityList = amenities.split(",");
            for (String amenity : amenityList) {
                String trimmed = amenity.trim();
                if (!trimmed.isEmpty()) {
                    spec = spec.and((root, query, cb) ->
                            cb.isMember(trimmed, root.get("amenities")));
                }
            }
        }

        return spec;
    }

    private BriefHotelDto mapToBriefDto(Hotel hotel) {
        String addressString = String.format(
                "%d %s, %s, %s, %s",
                hotel.getAddress().getHouseNumber(),
                hotel.getAddress().getStreet(),
                hotel.getAddress().getCity(),
                hotel.getAddress().getPostCode(),
                hotel.getAddress().getCountry()
        );

        return new BriefHotelDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                addressString,
                hotel.getContacts().getPhone()
        );
    }

    private FullHotelDto mapToFullDto(Hotel hotel) {
        return new FullHotelDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                hotel.getBrand(),
                hotel.getAddress(),
                hotel.getContacts(),
                hotel.getArrivalTime(),
                new ArrayList<>(hotel.getAmenities()) // defensive copy
        );
    }

    private Hotel mapToEntity(CreateHotelDto dto) {
        ArrivalTime arrivalTime = dto.arrivalTime() != null
                ? dto.arrivalTime()
                : ArrivalTime.builder()
                .checkIn("14:00")
                .checkOut("12:00")
                .build();

        return Hotel.builder()
                .name(dto.name())
                .description(dto.description())
                .brand(dto.brand())
                .address(dto.address())
                .contacts(dto.contacts())
                .arrivalTime(arrivalTime)
                .amenities(new ArrayList<>())
                .build();
    }
}