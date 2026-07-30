package com.greenpulse.service;

import com.greenpulse.dto.DistrictDTO;
import com.greenpulse.entity.District;
import com.greenpulse.entity.VegetationRecord;
import com.greenpulse.exception.ResourceNotFoundException;
import com.greenpulse.mapper.DistrictMapper;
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
public class DistrictService {

    private final DistrictRepository districtRepository;
    private final VegetationRecordRepository vegetationRecordRepository;
    private final DistrictMapper districtMapper;

    public List<DistrictDTO> getAllDistricts() {
        List<District> districts = districtRepository.findAll();
        return districts.stream()
                .map(this::enrichDistrictWithAnalytics)
                .collect(Collectors.toList());
    }

    public DistrictDTO getDistrictById(Long id) {
        District district = districtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("District not found with id: " + id));
        return enrichDistrictWithAnalytics(district);
    }

    public DistrictDTO getDistrictByName(String name) {
        District district = districtRepository.findByDistrictNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException("District not found: " + name));
        return enrichDistrictWithAnalytics(district);
    }

    public List<VegetationRecord> getDistrictHistory(Long districtId) {
        if (!districtRepository.existsById(districtId)) {
            throw new ResourceNotFoundException("District not found with id: " + districtId);
        }
        return vegetationRecordRepository.findByDistrictIdOrderByYearAscMonthAsc(districtId);
    }

    private DistrictDTO enrichDistrictWithAnalytics(District district) {
        DistrictDTO dto = districtMapper.toDto(district);

        List<VegetationRecord> latestList = vegetationRecordRepository.findLatestByDistrictId(district.getId());
        if (!latestList.isEmpty()) {
            VegetationRecord latest = latestList.get(0);
            dto.setLatestNdvi(latest.getNdvi());
            dto.setTrendStatus(determineTrend(district.getId()));
            dto.setAlertStatus(determineAlertStatus(district.getId()));
            dto.setPercentageChange(computePercentageChange(district.getId()));
        }

        return dto;
    }

    private Double computePercentageChange(Long districtId) {
        List<VegetationRecord> records = vegetationRecordRepository.findByDistrictIdOrderByYearAscMonthAsc(districtId);
        if (records.size() < 2) return null;

        VegetationRecord latest = records.get(records.size() - 1);
        VegetationRecord previous = records.get(records.size() - 2);
        return ((latest.getNdvi() - previous.getNdvi()) / previous.getNdvi()) * 100;
    }

    private String determineTrend(Long districtId) {
        List<VegetationRecord> records = vegetationRecordRepository.findByDistrictIdOrderByYearAscMonthAsc(districtId);
        if (records.size() < 3) return "STABLE";

        List<VegetationRecord> recent = records.subList(Math.max(0, records.size() - 3), records.size());
        double avgChange = 0;
        for (int i = 1; i < recent.size(); i++) {
            avgChange += recent.get(i).getNdvi() - recent.get(i - 1).getNdvi();
        }
        avgChange /= (recent.size() - 1);

        if (avgChange > 0.01) return "IMPROVING";
        if (avgChange < -0.01) return "DECLINING";
        return "STABLE";
    }

    private String determineAlertStatus(Long districtId) {
        List<VegetationRecord> records = vegetationRecordRepository.findByDistrictIdOrderByYearAscMonthAsc(districtId);
        if (records.size() < 2) return "NONE";

        VegetationRecord latest = records.get(records.size() - 1);
        VegetationRecord previous = records.get(records.size() - 2);

        if (latest.getNdvi() >= previous.getNdvi()) return "NONE";

        double pctChange = ((latest.getNdvi() - previous.getNdvi()) / previous.getNdvi()) * 100;
        double absPct = Math.abs(pctChange);

        if (absPct > 15) return "HIGH";
        if (absPct > 5) return "MEDIUM";
        return "LOW";
    }
}
