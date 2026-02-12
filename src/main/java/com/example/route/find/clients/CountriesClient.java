package com.example.route.find.clients;

import com.example.route.find.clients.dto.CountriesResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
public class CountriesClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public CountriesClient(ObjectMapper objectMapper,
                           @Value("${clients.countries.base-url}") String baseUrl,
                           @Value("${clients.countries.path}") String path
    ) {
        String fullUrl = baseUrl + path;
        this.restClient = RestClient.builder()
                .baseUrl(fullUrl)
                .build();
        this.objectMapper = objectMapper;
    }

    public List<CountriesResponseDTO> getCountries() {
        // берём как строку, чтобы не зависеть от кривого content-type
        String body = restClient.get()
                .retrieve()
                .body(String.class);

        return objectMapper.readValue(
                body,
                new TypeReference<>() {
                }
        );
    }
}
