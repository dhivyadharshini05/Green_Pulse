package com.greenpulse.service;

import com.greenpulse.dto.*;
import com.greenpulse.entity.VegetationRecord;
import com.greenpulse.exception.ResourceNotFoundException;
import com.greenpulse.repository.DistrictRepository;
import com.greenpulse.repository.VegetationRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private final VegetationRecordRepository vegetationRecordRepository;
    private final DistrictRepository districtRepository;

    private static final String[] MONTH_NAMES = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    public MonthComparisonDTO getMonthComparison(Long districtId) {
        if (!districtRepository.existsById(districtId)) {
            throw new ResourceNotFoundException("District not found with id: " + districtId);
        }

        List<VegetationRecord> records = vegetationRecordRepository.findByDistrictIdOrderByYearAscMonthAsc(districtId);
        if (records.size() < 2) {
            return MonthComparisonDTO.builder()
                    .previousMonthNdvi(null).currentMonthNdvi(null)
                    .difference(null).percentageChange(null)
                    .build();
        }

        VegetationRecord current = records.get(records.size() - 1);
        VegetationRecord previous = records.get(records.size() - 2);

        double diff = current.getNdvi() - previous.getNdvi();
        double pctChange = (diff / previous.getNdvi()) * 100;

        return MonthComparisonDTO.builder()
                .previousMonthNdvi(previous.getNdvi())
                .currentMonthNdvi(current.getNdvi())
                .previousMonthLabel(MONTH_NAMES[previous.getMonth() - 1] + " " + previous.getYear())
                .currentMonthLabel(MONTH_NAMES[current.getMonth() - 1] + " " + current.getYear())
                .difference(Math.round(diff * 10000.0) / 10000.0)
                .percentageChange(Math.round(pctChange * 100.0) / 100.0)
                .build();
    }

    public YearComparisonDTO getYearComparison(Long districtId) {
        if (!districtRepository.existsById(districtId)) {
            throw new ResourceNotFoundException("District not found with id: " + districtId);
        }

        List<VegetationRecord> records = vegetationRecordRepository.findByDistrictIdOrderByYearAscMonthAsc(districtId);
        if (records.size() < 12) {
            return YearComparisonDTO.builder()
                    .previousYearNdvi(null).currentYearNdvi(null)
                    .difference(null).percentageChange(null)
                    .build();
        }

        VegetationRecord current = records.get(records.size() - 1);
        int currentYear = current.getYear();
        int currentMonth = current.getMonth();

        Optional<VegetationRecord> prevYearRecord = vegetationRecordRepository
                .findByDistrictIdAndYearAndMonth(districtId, currentYear - 1, currentMonth);

        if (prevYearRecord.isEmpty()) {
            return YearComparisonDTO.builder()
                    .previousYearNdvi(null).currentYearNdvi(null)
                    .difference(null).percentageChange(null)
                    .build();
        }

        double diff = current.getNdvi() - prevYearRecord.get().getNdvi();
        double pctChange = (diff / prevYearRecord.get().getNdvi()) * 100;

        return YearComparisonDTO.builder()
                .previousYearNdvi(prevYearRecord.get().getNdvi())
                .currentYearNdvi(current.getNdvi())
                .previousYearLabel(MONTH_NAMES[currentMonth - 1] + " " + (currentYear - 1))
                .currentYearLabel(MONTH_NAMES[currentMonth - 1] + " " + currentYear)
                .monthName(MONTH_NAMES[currentMonth - 1])
                .difference(Math.round(diff * 10000.0) / 10000.0)
                .percentageChange(Math.round(pctChange * 100.0) / 100.0)
                .build();
    }

    public EnvironmentalSummaryDTO getEnvironmentalSummary(Long districtId) {
        if (!districtRepository.existsById(districtId)) {
            throw new ResourceNotFoundException("District not found with id: " + districtId);
        }

        var district = districtRepository.findById(districtId).orElseThrow();
        List<VegetationRecord> records = vegetationRecordRepository.findByDistrictIdOrderByYearAscMonthAsc(districtId);

        EnvironmentalSummaryDTO summary = EnvironmentalSummaryDTO.builder()
                .districtName(district.getDistrictName())
                .build();

        if (records.isEmpty()) return summary;

        VegetationRecord latest = records.get(records.size() - 1);
        summary.setLatestNdvi(latest.getNdvi());

        if (records.size() >= 3) {
            List<VegetationRecord> recent = records.subList(records.size() - 3, records.size());
            double avgChange = 0;
            for (int i = 1; i < recent.size(); i++) {
                avgChange += recent.get(i).getNdvi() - recent.get(i - 1).getNdvi();
            }
            avgChange /= (recent.size() - 1);
            summary.setTrend(avgChange > 0.01 ? "IMPROVING" : avgChange < -0.01 ? "DECLINING" : "STABLE");
        } else {
            summary.setTrend("STABLE");
        }

        if (records.size() >= 2) {
            VegetationRecord prev = records.get(records.size() - 2);
            double momChange = ((latest.getNdvi() - prev.getNdvi()) / prev.getNdvi()) * 100;
            summary.setMonthOverMonthChange(Math.round(momChange * 100.0) / 100.0);
        }

        Optional<VegetationRecord> prevYear = vegetationRecordRepository
                .findByDistrictIdAndYearAndMonth(districtId, latest.getYear() - 1, latest.getMonth());
        prevYear.ifPresent(py -> {
            double yoyChange = ((latest.getNdvi() - py.getNdvi()) / py.getNdvi()) * 100;
            summary.setYearOverYearChange(Math.round(yoyChange * 100.0) / 100.0);
        });

        if (records.size() >= 2) {
            VegetationRecord prev = records.get(records.size() - 2);
            if (latest.getNdvi() < prev.getNdvi()) {
                double pct = ((latest.getNdvi() - prev.getNdvi()) / prev.getNdvi()) * 100;
                double absPct = Math.abs(pct);
                summary.setAlertSeverity(absPct > 15 ? "HIGH" : absPct > 5 ? "MEDIUM" : "LOW");
            } else {
                summary.setAlertSeverity("NONE");
            }
        } else {
            summary.setAlertSeverity("NONE");
        }

        return summary;
    }

    public List<DistrictRankingDTO> getTopImproving() {
        return getRankedDistricts(true, true, 5);
    }

    public List<DistrictRankingDTO> getTopDeclining() {
        return getRankedDistricts(true, false, 5);
    }

    public List<DistrictRankingDTO> getHighestNdvi() {
        return getRankedDistricts(false, true, 5);
    }

    public List<DistrictRankingDTO> getLowestNdvi() {
        return getRankedDistricts(false, false, 5);
    }

    private List<DistrictRankingDTO> getRankedDistricts(boolean byChange, boolean ascending, int limit) {
        List<DistrictDTO> allDistricts = districtRepository.findAll().stream()
                .map(d -> {
                    DistrictDTO dto = new DistrictDTO();
                    dto.setId(d.getId());
                    dto.setDistrictName(d.getDistrictName());
                    return dto;
                })
                .collect(Collectors.toList());

        List<DistrictRankingDTO> rankings = new ArrayList<>();

        for (DistrictDTO d : allDistricts) {
            List<VegetationRecord> records = vegetationRecordRepository.findByDistrictIdOrderByYearAscMonthAsc(d.getId());
            if (records.size() < 2) continue;

            if (byChange) {
                VegetationRecord latest = records.get(records.size() - 1);
                VegetationRecord previous = records.get(records.size() - 2);
                double pctChange = ((latest.getNdvi() - previous.getNdvi()) / previous.getNdvi()) * 100;
                rankings.add(DistrictRankingDTO.builder()
                        .districtId(d.getId())
                        .districtName(d.getDistrictName())
                        .value(Math.round(pctChange * 100.0) / 100.0)
                        .build());
            } else {
                VegetationRecord latest = records.get(records.size() - 1);
                rankings.add(DistrictRankingDTO.builder()
                        .districtId(d.getId())
                        .districtName(d.getDistrictName())
                        .value(latest.getNdvi())
                        .build());
            }
        }

        if (byChange) {
            rankings.sort(ascending
                    ? Comparator.comparing(DistrictRankingDTO::getValue).reversed()
                    : Comparator.comparing(DistrictRankingDTO::getValue));
        } else {
            rankings.sort(ascending
                    ? Comparator.comparing(DistrictRankingDTO::getValue).reversed()
                    : Comparator.comparing(DistrictRankingDTO::getValue));
        }

        return rankings.stream().limit(limit).collect(Collectors.toList());
    }
}
