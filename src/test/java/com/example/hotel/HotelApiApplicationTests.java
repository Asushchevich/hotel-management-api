package com.example.hotel;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.jayway.jsonpath.JsonPath;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class HotelApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;
	private static Integer createdHotelId;

	@Test
	@Order(1)
	@DisplayName("POST /hotels — Создание отеля и получение ID")
	void createHotelTest() throws Exception {
		String hotelJson = """
            {
                "name": "DoubleTree by Hilton Minsk",
                "description": "Luxurious rooms in the center",
                "brand": "Hilton",
                "address": {
                    "houseNumber": 9,
                    "street": "Pobediteley Avenue",
                    "city": "Minsk",
                    "country": "Belarus",
                    "postCode": "220004"
                },
                "contacts": {
                    "phone": "+375 17 309-80-00",
                    "email": "doubletreeminsk.info@hilton.com"
                },
                "arrivalTime": {
                    "checkIn": "14:00",
                    "checkOut": "12:00"
                }
            }
            """;

		MvcResult result = mockMvc.perform(post("/property-view/hotels")
						.contentType(MediaType.APPLICATION_JSON)
						.content(hotelJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.name").value("DoubleTree by Hilton Minsk"))
				.andReturn();

		String response = result.getResponse().getContentAsString();
		createdHotelId = JsonPath.read(response, "$.id");
	}

	@Test
	@Order(2)
	@DisplayName("GET /hotels/{id} — Получение FullHotelDto по ID")
	void getFullHotelTest() throws Exception {
		mockMvc.perform(get("/property-view/hotels/" + createdHotelId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("DoubleTree by Hilton Minsk"))
				.andExpect(jsonPath("$.address.city").value("Minsk"));
	}

	@Test
	@Order(3)
	@DisplayName("POST /hotels/{id}/amenities — Добавление удобств")
	void addAmenitiesTest() throws Exception {
		String amenitiesJson = "[\"Free WiFi\", \"Fitness center\"]";

		mockMvc.perform(post("/property-view/hotels/" + createdHotelId + "/amenities")
						.contentType(MediaType.APPLICATION_JSON)
						.content(amenitiesJson))
				.andExpect(status().isOk());

		mockMvc.perform(get("/property-view/hotels/" + createdHotelId))
				.andExpect(jsonPath("$.amenities", hasItem("Free WiFi")))
				.andExpect(jsonPath("$.amenities", hasSize(greaterThanOrEqualTo(2))));
	}

	@Test
	@Order(4)
	@DisplayName("GET /search — Поиск (учитываем существующие данные)")
	void searchHotelsTest() throws Exception {
		mockMvc.perform(get("/property-view/search")
						.param("city", "Minsk"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$[*].name", hasItem("DoubleTree by Hilton Minsk")));
	}

	@Test
	@Order(5)
	@DisplayName("GET /histogram/{param} — Гистограмма")
	void histogramTest() throws Exception {
		mockMvc.perform(get("/property-view/histogram/city"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.Minsk", is(notNullValue())));

		mockMvc.perform(get("/property-view/histogram/amenities"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.['Free WiFi']", is(notNullValue())));
	}

	@Test
	@Order(6)
	@DisplayName("NEGATIVE: GET /hotels/{id} — Ожидаем 404 для несуществующего ID")
	void getNonExistingHotelTest() throws Exception {
		mockMvc.perform(get("/property-view/hotels/9999"))
				.andExpect(status().isNotFound());
	}

	@Test
	@Order(7)
	@DisplayName("VALIDATION: POST /hotels — Ожидаем 400 при пустом имени")
	void createInvalidHotelTest() throws Exception {
		String invalidJson = """
        {
            "name": "", 
            "brand": "Hilton"
        }
        """;

		mockMvc.perform(post("/property-view/hotels")
						.contentType(MediaType.APPLICATION_JSON)
						.content(invalidJson))
				.andExpect(status().isBadRequest());
	}
}