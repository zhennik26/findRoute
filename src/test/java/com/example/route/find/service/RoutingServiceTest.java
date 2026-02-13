package com.example.route.find.service;

import com.example.route.find.exceptions.NoRouteFoundException;
import com.example.route.find.exceptions.RouteFromNoBorderCountryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.example.route.find.service.RoutingService.TRYING_TO_ESCAPE_OR_REACH_COUNTRY_WITH_NO_BORDERS_MESSAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RoutingServiceTest {

    @Mock
    private CountryCache countryCache;

    @InjectMocks
    private RoutingService routingService;

    private static final Map<String, List<String>> BORDERS_MAP = Map.ofEntries(
            Map.entry("POL", List.of("DEU", "CZE", "SVK", "UKR", "BLR", "LTU")),
            Map.entry("DEU", List.of("POL", "CZE", "AUT", "CHE", "FRA", "LUX", "BEL", "NLD", "DNK")),
            Map.entry("CZE", List.of("POL", "DEU", "AUT", "SVK")),
            Map.entry("SVK", List.of("POL", "CZE", "AUT", "HUN", "UKR")),
            Map.entry("AUT", List.of("DEU", "CZE", "SVK", "HUN", "SVN", "ITA", "CHE", "LIE")),
            Map.entry("FRA", List.of("DEU", "CHE", "ITA", "MCO", "AND", "ESP", "BEL", "LUX")),
            Map.entry("ESP", List.of("FRA", "AND", "PRT")),
            Map.entry("PRT", List.of("ESP")),
            Map.entry("ITA", List.of("FRA", "CHE", "AUT", "SVN", "SMR", "VAT")),
            Map.entry("USA", List.of("CAN", "MEX")),
            Map.entry("CAN", List.of("USA")),
            Map.entry("MEX", List.of("USA", "GTM", "BLZ")),
            Map.entry("GTM", List.of("MEX", "BLZ", "SLV", "HND")),
            Map.entry("BLZ", List.of("MEX", "GTM")),
            Map.entry("AUS", Collections.emptyList()),
            Map.entry("NZL", Collections.emptyList()),
            Map.entry("CHE", List.of("DEU", "AUT", "ITA", "FRA", "LIE")),
            Map.entry("BEL", List.of("FRA", "DEU", "NLD", "LUX")),
            Map.entry("NLD", List.of("DEU", "BEL")),
            Map.entry("DNK", List.of("DEU")),
            Map.entry("LUX", List.of("DEU", "FRA", "BEL")),
            Map.entry("HUN", List.of("AUT", "SVK", "UKR", "ROU", "SRB", "HRV", "SVN")),
            Map.entry("UKR", List.of("POL", "SVK", "HUN", "ROU", "MDA", "BLR")),
            Map.entry("BLR", List.of("POL", "LTU", "LVA", "RUS", "UKR")),
            Map.entry("LTU", List.of("POL", "BLR", "LVA", "RUS"))
    );

    @BeforeEach
    void setUp() {
        BORDERS_MAP.forEach((country, borders) ->
                when(countryCache.getBorders(country)).thenReturn(borders)
        );
    }

    @Test
    void shouldReturnSingleCountryWhenOriginEqualsDestination() {
        List<String> route = routingService.findRoute("POL", "POL");

        assertThat(route).containsExactly("POL");
    }

    @ParameterizedTest
    @CsvSource({
            "AUS, USA",
            "POL, AUS",
            "AUS, NZL"
    })
    void shouldThrowExceptionWhenCountryHasNoBorders(String origin, String destination) {
        assertThatThrownBy(() -> routingService.findRoute(origin, destination))
                .isInstanceOf(RouteFromNoBorderCountryException.class)
                .hasMessage(TRYING_TO_ESCAPE_OR_REACH_COUNTRY_WITH_NO_BORDERS_MESSAGE);
    }

    @ParameterizedTest
    @CsvSource({
            "POL, DEU, 2",
            "USA, CAN, 2",
            "DEU, FRA, 2"
    })
    void shouldFindDirectRoute(String origin, String destination, int expectedLength) {
        List<String> route = routingService.findRoute(origin, destination);

        assertThat(route).hasSize(expectedLength);
        assertThat(route.get(0)).isEqualTo(origin);
        assertThat(route.get(route.size() - 1)).isEqualTo(destination);
    }

    @ParameterizedTest
    @CsvSource({
            "POL, PRT, 5",
            "POL, ESP, 4",
            "CAN, BLZ, 4",
            "POL, FRA, 3",
            "POL, ITA, 4"
    })
    void shouldFindRouteWithMultipleHops(String origin, String destination, int expectedLength) {
        List<String> route = routingService.findRoute(origin, destination);

        assertThat(route).hasSize(expectedLength);
        assertThat(route.get(0)).isEqualTo(origin);
        assertThat(route.get(route.size() - 1)).isEqualTo(destination);
        assertThat(route).doesNotHaveDuplicates();
    }

    @Test
    void shouldThrowExceptionWhenNoRouteBetweenDisconnectedComponents() {
        assertThatThrownBy(() -> routingService.findRoute("POL", "USA"))
                .isInstanceOf(NoRouteFoundException.class)
                .hasMessage("No route found for POL and USA");
    }

    @Test
    void shouldFindShortestPathInComplexGraph() {
        List<String> route = routingService.findRoute("POL", "FRA");

        assertThat(route).containsExactly("POL", "DEU", "FRA");
    }

    @Test
    void shouldFindExactRouteForCanadaToBelize() {
        List<String> route = routingService.findRoute("CAN", "BLZ");

        assertThat(route).containsExactly("CAN", "USA", "MEX", "BLZ");
    }

    @Test
    void shouldFindExactRouteForPolandToPortugal() {
        List<String> route = routingService.findRoute("POL", "PRT");

        assertThat(route).containsExactly("POL", "DEU", "FRA", "ESP", "PRT");
    }

    @Nested
    class EdgeCases {

        @Test
        void shouldHandleCountryWithSingleNeighbor() {
            List<String> route = routingService.findRoute("CAN", "MEX");

            assertThat(route).containsExactly("CAN", "USA", "MEX");
        }

        @Test
        void shouldNotRevisitCountriesInPath() {
            List<String> route = routingService.findRoute("POL", "DNK");

            assertThat(route).doesNotHaveDuplicates();
            assertThat(route.get(0)).isEqualTo("POL");
            assertThat(route.get(route.size() - 1)).isEqualTo("DNK");
        }

        @Test
        void shouldHandleLongPath() {
            List<String> route = routingService.findRoute("CAN", "GTM");

            assertThat(route).containsExactly("CAN", "USA", "MEX", "GTM");
        }
    }
}
