package ru.kurs.starwars;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.kurs.starwars.dto.FilmDto;
import ru.kurs.starwars.dto.PersonDto;
import ru.kurs.starwars.dto.PlanetDto;

import java.io.IOException;

public class SwapiClient {
    private static final Logger logger = LogManager.getLogger(SwapiClient.class);
    private static final String BASE_URL = "https://swapi.dev/api/";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PersonDto getPerson(int id) throws IOException {
        String json = getJson(BASE_URL + "people/" + id + "/");
        return objectMapper.readValue(json, PersonDto.class);
    }

    public PlanetDto getPlanet(int id) throws IOException {
        String json = getJson(BASE_URL + "planets/" + id + "/");
        return objectMapper.readValue(json, PlanetDto.class);
    }

    public FilmDto getFilm(String url) throws IOException {
        String json = getJson(url);
        return objectMapper.readValue(json, FilmDto.class);
    }

    private String getJson(String url) throws IOException {
        logger.info("GET {}", url);
        Response response = RestAssured.given()
                .config(RestAssured.config().httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 10000)
                        .setParam("http.socket.timeout", 15000)))
                .accept("application/json")
                .queryParam("format", "json")
                .get(url);
        if (response.statusCode() != 200) {
            throw new IOException("SWAPI вернул HTTP " + response.statusCode() + ".");
        }
        String json = response.asString();
        if (json.isBlank() || json.trim().equals("null")) {
            throw new IOException("SWAPI вернул пустой ответ.");
        }
        return json;
    }
}
