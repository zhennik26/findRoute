package com.example.route.find.controller;

import com.example.route.find.controller.dto.RouteResponse;
import com.example.route.find.controller.validation.CountryCode;
import com.example.route.find.service.RoutingService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;


import java.util.List;


@RestController
@RequestMapping("/routing")
@RequiredArgsConstructor
@Validated
public class RoutingController {

    private final RoutingService routingService;

    @GetMapping("/{origin}/{destination}")
    public ResponseEntity<?> getRoute(@PathVariable @CountryCode String origin,
                                      @PathVariable @CountryCode String destination) {
        List<String> route = routingService.findRoute(origin, destination);
        return ResponseEntity.ok(new RouteResponse(route));
    }
}
