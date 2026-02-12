package com.example.route.find.service;

import com.example.route.find.exceptions.NoRouteFoundException;
import com.example.route.find.exceptions.RouteFromNoBorderCountryException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoutingService {

    private final CountryCache countryCache;

    public List<String> findRoute(String start, String end) {
        if (start.equals(end)) {
            return List.of(start);
        }
        if (countryCache.getBorders(start).isEmpty() || countryCache.getBorders(end).isEmpty()) {
            log.info("No borders found");
            throw new RouteFromNoBorderCountryException("Trying to escape or reach country with no borders");
        }
        return bfs(start, end);
    }

    private List<String> bfs(String start, String end) {
        Queue<String> queue = new ArrayDeque<>();
        Map<String, String> predecessors = new HashMap<>();
        Set<String> visited = new HashSet<>();
        queue.offer(start);
        visited.add(start);
        predecessors.put(start, null);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            List<String> neighbors = countryCache.getBorders(current);

            for (String neighbor : neighbors) {
                if (visited.add(neighbor)) {
                    predecessors.put(neighbor, current);
                    if (neighbor.equals(end)) {
                        return reconstructPath(predecessors, end);
                    }
                    queue.offer(neighbor);
                }
            }
        }

        log.error("No route found for {} and {}", start, end);
        throw new NoRouteFoundException("No route found for " + start + " and " + end);
    }

    private List<String> reconstructPath(Map<String, String> predecessors, String end) {
        LinkedList<String> path = new LinkedList<>();
        String current = end;

        while (current != null) {
            path.addFirst(current);
            current = predecessors.get(current);
        }

        return path;
    }
}
