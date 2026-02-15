package com.cfr.countryroutetest.controller;

import com.cfr.countryroutetest.service.RoutingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class RoutingController {

    private final RoutingService routingService;

    public RoutingController(RoutingService routingService) {
        this.routingService = routingService;
    }

    @GetMapping("/routing/{origin}/{destination}")
    public ResponseEntity<Map<String, List<String>>> getRoute(
            @PathVariable String origin,
            @PathVariable String destination
    ) {
        try {
            List<String> route = routingService.findRoute(origin, destination);
            return ResponseEntity.ok(Map.of("route", route));
        } catch (RoutingService.NoRouteException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
