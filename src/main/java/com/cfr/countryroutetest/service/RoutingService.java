package com.cfr.countryroutetest.service;

import com.cfr.countryroutetest.model.Country;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RoutingService {

    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${routing.countries-path:classpath:countries.json}")
    private String countriesPath;

    private Map<String, List<String>> adjacency = new HashMap<>();

    public RoutingService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void loadCountries() {
        try {
            Resource resource = resourceLoader.getResource(countriesPath);
            try (InputStream is = resource.getInputStream()) {
                List<Country> countries = objectMapper.readValue(is, new TypeReference<>() {});
                buildGraph(countries);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load countries data from " + countriesPath, e);
        }
    }

    private void buildGraph(List<Country> countries) {
        Map<String, List<String>> graph = new HashMap<>();
        for (Country c : countries) {
            String cca3 = c.getCca3();
            if (cca3 == null) continue;
            List<String> borders = c.getBorders();
            if (borders == null) borders = List.of();
            graph.put(cca3, new ArrayList<>(borders));
        }
        this.adjacency = graph;
    }

    public List<String> findRoute(String origin, String destination) {
        String from = origin.toUpperCase();
        String to = destination.toUpperCase();

        if (!adjacency.containsKey(from)) {
            throw new NoRouteException("Unknown origin country: " + origin);
        }
        if (!adjacency.containsKey(to)) {
            throw new NoRouteException("Unknown destination country: " + destination);
        }
        if (from.equals(to)) {
            return List.of(from);
        }

        Deque<String> queue = new ArrayDeque<>();
        Map<String, String> parent = new HashMap<>();
        queue.add(from);
        parent.put(from, null);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(to)) {
                return buildPath(parent, to);
            }
            for (String neighbour : adjacency.getOrDefault(current, List.of())) {
                if (!parent.containsKey(neighbour)) {
                    parent.put(neighbour, current);
                    queue.add(neighbour);
                }
            }
        }

        throw new NoRouteException("No land route from " + origin + " to " + destination);
    }

    private List<String> buildPath(Map<String, String> parent, String to) {
        Deque<String> stack = new ArrayDeque<>();
        String cur = to;
        while (cur != null) {
            stack.push(cur);
            cur = parent.get(cur);
        }
        return new ArrayList<>(stack);
    }

    public static class NoRouteException extends RuntimeException {
        public NoRouteException(String message) {
            super(message);
        }
    }
}
