package com.example.route.find.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.example.route.find.clients.CountriesClient;
import com.example.route.find.exceptions.NoRouteFoundException;
import com.example.route.find.service.CountryCache;
import com.example.route.find.service.RoutingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Primary;
import org.springframework.core.metrics.ApplicationStartup;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoutingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoutingService routingService;

    @Autowired
    private CountryCache countryCache;

    @TestConfiguration
    @ComponentScan(excludeFilters = @ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE,
            value = {ApplicationStartup.class, CountryCache.class}))
    static class TestConfig {
        @Bean
        @Primary
        public RoutingService routingService() {
            return mock(RoutingService.class);
        }

        @Bean
        @Primary
        public CountryCache countryCache() {
            return mock(CountryCache.class);
        }

        @Bean
        @Primary
        public CountriesClient countriesClient() {
            return mock(CountriesClient.class);
        }
    }

    @Test
    void shouldReturnRouteWhenValidCountryCodes() throws Exception {
        when(countryCache.exists("USA")).thenReturn(true);
        when(countryCache.exists("CAN")).thenReturn(true);
        when(routingService.findRoute("USA", "CAN"))
                .thenReturn(List.of("USA", "CAN"));

        mockMvc.perform(get("/routing/USA/CAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("USA"))
                .andExpect(jsonPath("$.route[1]").value("CAN"));
    }

    @Test
    void shouldReturnBadRequestWhenOriginCountryNotFound() throws Exception {
        when(countryCache.exists("XXX")).thenReturn(false);

        mockMvc.perform(get("/routing/XXX/CAN"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenDestinationCountryNotFound() throws Exception {
        when(countryCache.exists("USA")).thenReturn(true);
        when(countryCache.exists("YYY")).thenReturn(false);

        mockMvc.perform(get("/routing/USA/YYY"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenNoRouteFound() throws Exception {
        when(countryCache.exists("USA")).thenReturn(true);
        when(countryCache.exists("AUS")).thenReturn(true);
        when(routingService.findRoute("USA", "AUS"))
                .thenThrow(new NoRouteFoundException("No route found for USA and AUS"));

        mockMvc.perform(get("/routing/USA/AUS"))
                .andExpect(status().isBadRequest());
    }
}
