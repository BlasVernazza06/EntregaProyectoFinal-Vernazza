package com.turnosmedicos.services;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WorldClockService {

    private static final String URL = "http://worldclockapi.com/api/json/utc/now";
    private static final DateTimeFormatter[] ACCEPTED_FORMATS = new DateTimeFormatter[] {
        DateTimeFormatter.ISO_DATE_TIME // "2025-03-10T14:00" or "2025-03-10T14:00Z"
    };

    public LocalDateTime obtenerFechaActual() {
        try {
            RestTemplate rest = new RestTemplate();
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = rest.getForObject(URL, Map.class);
            if (resp == null) return LocalDateTime.now();

            Object current = resp.get("currentDateTime");
            if (current == null) return LocalDateTime.now();

            String fechaStr = current.toString();
            // el API suele devolver algo parseable por ISO_DATE_TIME
            return LocalDateTime.parse(fechaStr);
        } catch (Exception e) {
            // fallback local
            return LocalDateTime.now();
        }
    }
}
