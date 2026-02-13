package com.example.route.find.service;

import com.example.route.find.clients.CountriesClient;
import com.example.route.find.clients.dto.CountriesResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
public class CountryCache {
    private final Map<String, List<String>> countries = new ConcurrentHashMap<>();

    private final CountriesClient countriesClient;

    public List<String> getBorders(String cca3) {
        return countries.getOrDefault(cca3, List.of());
    }

    public boolean exists(String cca3) {
        return countries.containsKey(cca3);
    }

    @EventListener(value = ApplicationReadyEvent.class)
    @Profile("!test")
    private void loadCountries() {
        if (countriesClient != null) {
            List<CountriesResponseDTO> all = countriesClient.getCountries();
            all.forEach(c ->
                    countries.put(c.getCca3(),
                            c.getBorders() != null ? List.copyOf(c.getBorders()) : List.of())
            );
            log.info("Loaded countries: {}, {}", countries.size(), countries.keySet());
        }
    }
}
