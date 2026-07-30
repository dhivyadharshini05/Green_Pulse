package com.greenpulse.service;

import com.greenpulse.entity.Alert;
import com.greenpulse.entity.District;
import com.greenpulse.entity.VegetationRecord;
import com.greenpulse.repository.AlertRepository;
import com.greenpulse.repository.DistrictRepository;
import com.greenpulse.repository.VegetationRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ModisSyncService {

    private final DistrictRepository districtRepository;
    private final VegetationRecordRepository vegetationRecordRepository;
    private final AlertRepository alertRepository;
    private final ModisService modisService;

    @Scheduled(cron = "0 0 12 1 * ?")
    @Transactional
    public void syncLatestMonth() {
        YearMonth lastMonth = YearMonth.now().minusMonths(1);
        int year = lastMonth.getYear();
        int month = lastMonth.getMonthValue();

        log.info("Syncing MODIS data for {}-{}...", year, month);
        List<District> districts = districtRepository.findAll();
        int added = 0;

        for (District d : districts) {
            if (vegetationRecordRepository.findByDistrictIdAndYearAndMonth(d.getId(), year, month).isPresent()) {
                continue;
            }

            Map<Integer, Double> data = modisService.fetchYearlyNdvi(d.getLatitude(), d.getLongitude(), year);
            Double ndvi = data.get(month);
            if (ndvi == null) {
                log.warn("No MODIS data yet for district {} ({}-{})", d.getDistrictName(), year, month);
                continue;
            }

            vegetationRecordRepository.save(VegetationRecord.builder()
                .district(d).year(year).month(month).ndvi(ndvi).build());
            added++;
        }

        if (added > 0) {
            generateAlertsForMonth(year, month);
        }
        log.info("Sync complete: {} new records for {}-{}", added, year, month);
    }

    private void generateAlertsForMonth(int year, int month) {
        List<District> districts = districtRepository.findAll();
        int alerts = 0;
        for (District d : districts) {
            List<VegetationRecord> records = vegetationRecordRepository
                .findByDistrictIdOrderByYearAscMonthAsc(d.getId());
            if (records.size() < 2) continue;

            VegetationRecord current = records.get(records.size() - 1);
            VegetationRecord previous = records.get(records.size() - 2);
            if (current.getNdvi() >= previous.getNdvi()) continue;

            double pct = ((current.getNdvi() - previous.getNdvi()) / previous.getNdvi()) * 100;
            double absPct = Math.abs(pct);
            String sev = absPct > 15 ? "HIGH" : absPct > 5 ? "MEDIUM" : "LOW";

            alertRepository.save(Alert.builder()
                .district(d).previousNdvi(previous.getNdvi())
                .currentNdvi(current.getNdvi())
                .percentageChange(Math.round(pct * 100.0) / 100.0)
                .severity(sev).build());
            alerts++;
        }
        log.info("Generated {} alerts for {}-{}", alerts, year, month);
    }
}
