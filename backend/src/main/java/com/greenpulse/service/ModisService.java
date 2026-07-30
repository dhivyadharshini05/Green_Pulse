package com.greenpulse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ModisService {

    private static final String BASE_URL = "https://modis.ornl.gov/rst/api/v1";
    private static final String PRODUCT = "MOD13Q1";
    private static final int MAX_TILES = 10;
    private static final int DISTRICT_RADIUS_KM = 15;
    private static final double MIN_VALID_NDVI = 0.05;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final Map<String, List<String>> datesCache = new ConcurrentHashMap<>();

    public ModisService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public Map<Integer, Double> fetchYearlyNdvi(double lat, double lon, int year) {
        return fetchWithRetry(lat, lon, year, 0);
    }

    private Map<Integer, Double> fetchWithRetry(double lat, double lon, int year, int attempt) {
        Map<Integer, Double> monthlyNdvi = new HashMap<>();
        int kmRadius = kmRadiusForAttempt(attempt);
        double[] offset = OFFSETS[Math.min(attempt, OFFSETS.length - 1)];
        double queryLat = lat + offset[0];
        double queryLon = lon + offset[1];

        try {
            List<String> allDates = getDates(queryLat, queryLon);
            if (allDates.isEmpty()) {
                log.warn("No dates available at ({},{}), attempt {}", queryLat, queryLon, attempt);
                return retryOrEmpty(lat, lon, year, attempt);
            }

            List<String> yearDates = allDates.stream()
                .filter(d -> {
                    try { return Integer.parseInt(d.substring(1, 5)) == year; }
                    catch (Exception e) { return false; }
                })
                .sorted()
                .collect(Collectors.toList());

            if (yearDates.isEmpty()) {
                log.warn("No dates for year {} at ({},{}), attempt {}", year, queryLat, queryLon, attempt);
                return retryOrEmpty(lat, lon, year, attempt);
            }

            Map<Integer, List<String>> monthDates = new HashMap<>();
            for (String d : yearDates) {
                try {
                    int doy = Integer.parseInt(d.substring(5));
                    int month = LocalDate.ofYearDay(year, doy).getMonthValue();
                    monthDates.computeIfAbsent(month, k -> new ArrayList<>()).add(d);
                } catch (Exception ignored) {}
            }

            Map<String, Double> batchResults = fetchBatchNdvi(queryLat, queryLon, yearDates, kmRadius);

            for (int month = 1; month <= 12; month++) {
                List<String> dates = monthDates.get(month);
                if (dates == null || dates.isEmpty()) continue;
                String bestDate = findClosestToMidMonth(dates, year, month);
                Double ndvi = batchResults.get(bestDate);
                if (ndvi != null && ndvi >= MIN_VALID_NDVI) {
                    monthlyNdvi.put(month, Math.round(ndvi * 100.0) / 100.0);
                }
            }

            if (monthlyNdvi.isEmpty()) {
                log.warn("No valid NDVI at ({},{}), radius {}km, attempt {}", queryLat, queryLon, kmRadius, attempt);
                return retryOrEmpty(lat, lon, year, attempt);
            }

            if (attempt > 0) {
                log.info("Found NDVI at ({},{}) on attempt {} (offset {}, radius {}km)",
                    queryLat, queryLon, attempt, Arrays.toString(offset), kmRadius);
            }
        } catch (Exception e) {
            log.warn("MODIS fetch error at ({},{}): {}", queryLat, queryLon, e.getMessage());
            return retryOrEmpty(lat, lon, year, attempt);
        }
        return monthlyNdvi;
    }

    private Map<Integer, Double> retryOrEmpty(double lat, double lon, int year, int attempt) {
        if (attempt < 8) {
            return fetchWithRetry(lat, lon, year, attempt + 1);
        }
        log.error("All 9 attempts exhausted for ({},{}), year {}", lat, lon, year);
        return new HashMap<>();
    }

    private static final double[][] OFFSETS = {
        {0, 0},      {0.05, 0},    {-0.05, 0},   {0, 0.05},
        {0, -0.05},  {0.07, 0.07}, {-0.07, 0.07}, {0.07, -0.07},
        {-0.07, -0.07}
    };

    private int kmRadiusForAttempt(int attempt) {
        return DISTRICT_RADIUS_KM + (attempt * 2);
    }

    private List<String> getDates(double lat, double lon) {
        String cacheKey = (Math.round(lat * 10) / 10.0) + "," + (Math.round(lon * 10) / 10.0);
        return datesCache.computeIfAbsent(cacheKey, k -> {
            try {
                String datesUrl = BASE_URL + "/" + PRODUCT + "/dates?latitude=" + lat + "&longitude=" + lon;
                String datesJson = restTemplate.getForObject(datesUrl, String.class);
                JsonNode datesNode = objectMapper.readTree(datesJson).get("dates");
                List<String> dates = new ArrayList<>();
                if (datesNode != null && datesNode.isArray()) {
                    for (JsonNode d : datesNode) {
                        JsonNode dateNode = d.get("modis_date");
                        if (dateNode != null && !dateNode.isNull()) {
                            dates.add(dateNode.asText());
                        }
                    }
                }
                return dates;
            } catch (Exception e) {
                log.warn("Failed to get dates for ({},{}): {}", lat, lon, e.getMessage());
                return new ArrayList<>();
            }
        });
    }

    private Map<String, Double> fetchBatchNdvi(double lat, double lon, List<String> dates, int kmRadius) {
        Map<String, Double> results = new HashMap<>();
        for (int i = 0; i < dates.size(); i += MAX_TILES) {
            List<String> chunk = dates.subList(i, Math.min(i + MAX_TILES, dates.size()));
            results.putAll(fetchRangeNdvi(lat, lon, chunk.get(0), chunk.get(chunk.size() - 1), kmRadius));
        }
        return results;
    }

    private Map<String, Double> fetchRangeNdvi(double lat, double lon, String startDate, String endDate, int kmRadius) {
        Map<String, Double> results = new HashMap<>();
        try {
            String url = BASE_URL + "/" + PRODUCT + "/subset?latitude=" + lat + "&longitude=" + lon
                + "&startDate=" + startDate + "&endDate=" + endDate
                + "&kmAboveBelow=" + kmRadius + "&kmLeftRight=" + kmRadius;
            String json = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(json);

            JsonNode subsets = root.get("subset");
            if (subsets != null && subsets.isArray()) {
                for (JsonNode s : subsets) {
                    String band = s.has("band") ? s.get("band").asText() : "";
                    if (!band.contains("NDVI") && !band.contains("ndvi")) continue;

                    String modisDate = s.has("modis_date") ? s.get("modis_date").asText() : "";
                    if (modisDate.isEmpty()) continue;

                    double scale = s.has("scale") ? s.get("scale").asDouble() : 0.0001;
                    JsonNode data = s.get("data");
                    if (data != null && data.isArray() && data.size() > 0) {
                        double sum = 0;
                        int count = 0;
                        for (JsonNode pixel : data) {
                            if (pixel != null && !pixel.isNull() && pixel.asDouble() * scale >= MIN_VALID_NDVI) {
                                sum += pixel.asDouble();
                                count++;
                            }
                        }
                        if (count > 0) {
                            results.put(modisDate, (sum / count) * scale);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Range fetch failed {}..{}: {}", startDate, endDate, e.getMessage());
        }
        return results;
    }

    private String findClosestToMidMonth(List<String> dates, int year, int month) {
        int midDay = LocalDate.of(year, month, 15).getDayOfYear();
        String best = dates.get(0);
        int bestDiff = Integer.MAX_VALUE;
        for (String d : dates) {
            try {
                int doy = Integer.parseInt(d.substring(5));
                int diff = Math.abs(doy - midDay);
                if (diff < bestDiff) {
                    bestDiff = diff;
                    best = d;
                }
            } catch (Exception ignored) {}
        }
        return best;
    }
}
