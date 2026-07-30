package com.greenpulse.seed;

import com.greenpulse.entity.Alert;
import com.greenpulse.entity.District;
import com.greenpulse.entity.VegetationRecord;
import com.greenpulse.repository.AlertRepository;
import com.greenpulse.repository.DistrictRepository;
import com.greenpulse.repository.VegetationRecordRepository;
import com.greenpulse.service.ModisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final DistrictRepository districtRepository;
    private final VegetationRecordRepository vegetationRecordRepository;
    private final AlertRepository alertRepository;
    private final ModisService modisService;

    private static final Map<String, double[]> FALLBACK_NDVI = new LinkedHashMap<>();

    static {
        FALLBACK_NDVI.put("Ariyalur", new double[]{0.42, 0.07});
        FALLBACK_NDVI.put("Chengalpattu", new double[]{0.53, 0.07});
        FALLBACK_NDVI.put("Chennai", new double[]{0.48, 0.07});
        FALLBACK_NDVI.put("Coimbatore", new double[]{0.68, 0.06});
        FALLBACK_NDVI.put("Cuddalore", new double[]{0.65, 0.06});
        FALLBACK_NDVI.put("Dharmapuri", new double[]{0.38, 0.06});
        FALLBACK_NDVI.put("Dindigul", new double[]{0.50, 0.06});
        FALLBACK_NDVI.put("Erode", new double[]{0.44, 0.06});
        FALLBACK_NDVI.put("Kallakurichi", new double[]{0.40, 0.06});
        FALLBACK_NDVI.put("Kanchipuram", new double[]{0.47, 0.06});
        FALLBACK_NDVI.put("Kanyakumari", new double[]{0.71, 0.06});
        FALLBACK_NDVI.put("Karur", new double[]{0.42, 0.06});
        FALLBACK_NDVI.put("Krishnagiri", new double[]{0.39, 0.06});
        FALLBACK_NDVI.put("Madurai", new double[]{0.48, 0.06});
        FALLBACK_NDVI.put("Mayiladuthurai", new double[]{0.58, 0.06});
        FALLBACK_NDVI.put("Nagapattinam", new double[]{0.61, 0.06});
        FALLBACK_NDVI.put("Namakkal", new double[]{0.43, 0.06});
        FALLBACK_NDVI.put("Nilgiris", new double[]{0.78, 0.06});
        FALLBACK_NDVI.put("Perambalur", new double[]{0.40, 0.06});
        FALLBACK_NDVI.put("Pudukkottai", new double[]{0.46, 0.06});
        FALLBACK_NDVI.put("Ramanathapuram", new double[]{0.31, 0.06});
        FALLBACK_NDVI.put("Ranipet", new double[]{0.42, 0.06});
        FALLBACK_NDVI.put("Salem", new double[]{0.45, 0.06});
        FALLBACK_NDVI.put("Sivaganga", new double[]{0.37, 0.06});
        FALLBACK_NDVI.put("Tenkasi", new double[]{0.60, 0.06});
        FALLBACK_NDVI.put("Thanjavur", new double[]{0.59, 0.06});
        FALLBACK_NDVI.put("Theni", new double[]{0.56, 0.06});
        FALLBACK_NDVI.put("Tiruchirappalli", new double[]{0.47, 0.06});
        FALLBACK_NDVI.put("Tirunelveli", new double[]{0.52, 0.06});
        FALLBACK_NDVI.put("Tirupathur", new double[]{0.41, 0.06});
        FALLBACK_NDVI.put("Tiruppur", new double[]{0.46, 0.06});
        FALLBACK_NDVI.put("Tiruvallur", new double[]{0.50, 0.06});
        FALLBACK_NDVI.put("Tiruvannamalai", new double[]{0.39, 0.06});
        FALLBACK_NDVI.put("Tiruvarur", new double[]{0.57, 0.06});
        FALLBACK_NDVI.put("Thoothukudi", new double[]{0.34, 0.06});
        FALLBACK_NDVI.put("Vellore", new double[]{0.43, 0.06});
        FALLBACK_NDVI.put("Villupuram", new double[]{0.42, 0.06});
        FALLBACK_NDVI.put("Virudhunagar", new double[]{0.32, 0.06});
    }

    private static final double[][] DISTRICT_COORDS = {
        {11.1380, 79.0770}, {12.6900, 79.9800}, {13.0827, 80.2707},
        {11.0168, 76.9558}, {11.7440, 79.7700}, {12.1270, 78.1600},
        {10.3620, 77.9700}, {11.3410, 77.7170}, {11.7500, 78.9600},
        {12.8300, 79.7100}, {8.0880, 77.5380}, {10.9570, 78.0770},
        {12.5200, 78.2100}, {9.9252, 78.1198}, {11.1000, 79.6500},
        {10.7650, 79.8400}, {11.2200, 78.1600}, {11.4100, 76.7000},
        {11.2300, 78.8800}, {10.3800, 78.8200}, {9.3700, 78.8400},
        {12.9300, 79.3400}, {11.6500, 78.1600}, {9.8500, 78.4800},
        {8.9600, 77.3100}, {10.7860, 79.1370}, {10.0100, 77.4800},
        {10.7905, 78.7047}, {8.7139, 77.7567}, {12.5000, 78.5700},
        {11.1100, 77.3400}, {13.1400, 79.9100}, {12.2200, 79.0700},
        {10.7700, 79.6500}, {8.8100, 78.1400}, {12.9200, 79.1300},
        {11.9400, 79.4900}, {9.5800, 77.9600}
    };

    @Override
    @Transactional
    public void run(String... args) {
        if (districtRepository.count() == 0) {
            log.info("Seeding districts...");
            seedDistricts();
        }

        if (vegetationRecordRepository.count() > 0) {
            log.info("Clearing existing vegetation records to re-fetch from satellite...");
            vegetationRecordRepository.deleteAllInBatch();
        }

        boolean csvLoaded = tryLoadCsv();
        if (csvLoaded) {
            seedAlerts();
            log.info("Seeding complete — all data sourced from GEE-exported CSV.");
            return;
        }

        log.info("CSV not found. Attempting live MODIS API...");
        boolean modisOk = seedFromModisApi();
        if (!modisOk) {
            log.error("MODIS API unreachable. Run 'data/export_ndvi_python.py' to export the CSV and place it at backend/src/main/resources/data/ndvi_records.csv");
            return;
        }

        seedAlerts();
        log.info("Seeding complete — all data sourced from MODIS satellite API.");
    }

    private void seedDistricts() {
        List<String> names = FALLBACK_NDVI.keySet().stream().toList();
        for (int i = 0; i < names.size(); i++) {
            District d = District.builder()
                    .districtName(names.get(i))
                    .latitude(DISTRICT_COORDS[i][0])
                    .longitude(DISTRICT_COORDS[i][1])
                    .build();
            districtRepository.save(d);
        }
        log.info("Seeded {} districts.", names.size());
    }

    private boolean tryLoadCsv() {
        try {
            ClassPathResource resource = new ClassPathResource("data/ndvi_records.csv");
            if (!resource.exists()) {
                log.info("No ndvi_records.csv found.");
                return false;
            }

            log.info("Loading real NDVI data from CSV...");
            Map<String, District> districtMap = new LinkedHashMap<>();
            districtRepository.findAll().forEach(d -> districtMap.put(d.getDistrictName().toLowerCase(), d));

            int count = 0;
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.isBlank()) continue;
                    String[] parts = line.split(",");
                    if (parts.length < 4) continue;

                    String name = parts[0].trim().toLowerCase();
                    int year = Integer.parseInt(parts[1].trim());
                    int month = Integer.parseInt(parts[2].trim());
                    double ndvi = Double.parseDouble(parts[3].trim());

                    District district = districtMap.get(name);
                    if (district == null) {
                        log.warn("Unknown district in CSV: {}", parts[0]);
                        continue;
                    }

                    vegetationRecordRepository.save(VegetationRecord.builder()
                            .district(district).year(year).month(month).ndvi(ndvi).build());
                    count++;
                }
            }
            log.info("Loaded {} NDVI records from CSV.", count);
            return count > 0;

        } catch (Exception e) {
            log.warn("Failed to load CSV: {}", e.getMessage());
            return false;
        }
    }

    private boolean seedFromModisApi() {
        log.info("Fetching real MODIS NDVI data from ORNL DAAC (2 years)...");
        List<District> districts = districtRepository.findAll();
        if (districts.isEmpty()) return false;

        Executor executor = Executors.newFixedThreadPool(5);
        YearMonth now = YearMonth.now();
        int currentYear = now.getYear();
        int currentMonth = now.getMonthValue();
        int startYear = currentYear - 1;

        Map<Integer, Double> probe = modisService.fetchYearlyNdvi(
            districts.get(0).getLatitude(), districts.get(0).getLongitude(), currentYear);
        if (probe.isEmpty()) {
            log.warn("MODIS API unreachable.");
            return false;
        }

        AtomicInteger total = new AtomicInteger(0);
        AtomicInteger failed = new AtomicInteger(0);

        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (District d : districts) {
            futures.add(CompletableFuture.runAsync(() -> {
                for (int year = startYear; year <= currentYear; year++) {
                    int maxMonth = (year == currentYear) ? currentMonth - 1 : 12;
                    if (maxMonth < 1) continue;
                    try {
                        Map<Integer, Double> monthly = modisService.fetchYearlyNdvi(
                            d.getLatitude(), d.getLongitude(), year);
                        synchronized (this) {
                            for (int month = 1; month <= maxMonth; month++) {
                                if (vegetationRecordRepository.findByDistrictIdAndYearAndMonth(d.getId(), year, month).isPresent())
                                    continue;
                                Double ndvi = monthly.get(month);
                                if (ndvi == null) { failed.incrementAndGet(); continue; }
                                vegetationRecordRepository.save(VegetationRecord.builder()
                                    .district(d).year(year).month(month).ndvi(ndvi).build());
                                total.incrementAndGet();
                            }
                        }
                    } catch (Exception e) {
                        log.warn("Failed district {} year {}: {}", d.getDistrictName(), year, e.getMessage());
                    }
                }
            }, executor));
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        log.info("MODIS seeding done: {} records added, {} months unavailable.", total.get(), failed.get());
        return total.get() > 0;
    }

    private void seedAlerts() {
        if (alertRepository.count() > 0) {
            log.info("Alerts already exist, skipping.");
            return;
        }
        List<District> districts = districtRepository.findAll();
        int count = 0;
        for (District district : districts) {
            List<VegetationRecord> records = vegetationRecordRepository
                    .findByDistrictIdOrderByYearAscMonthAsc(district.getId());
            if (records.size() < 2) continue;

            VegetationRecord current = records.get(records.size() - 1);
            VegetationRecord previous = records.get(records.size() - 2);
            if (current.getNdvi() >= previous.getNdvi()) continue;

            double pct = ((current.getNdvi() - previous.getNdvi()) / previous.getNdvi()) * 100;
            double absPct = Math.abs(pct);
            String sev = absPct > 15 ? "HIGH" : absPct > 5 ? "MEDIUM" : "LOW";

            alertRepository.save(Alert.builder()
                    .district(district).previousNdvi(previous.getNdvi())
                    .currentNdvi(current.getNdvi())
                    .percentageChange(Math.round(pct * 100.0) / 100.0)
                    .severity(sev).build());
            count++;
        }
        log.info("Seeded {} alerts.", count);
    }
}
