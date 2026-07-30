package com.greenpulse.service;

import com.greenpulse.dto.AlertDTO;
import com.greenpulse.entity.Alert;
import com.greenpulse.entity.District;
import com.greenpulse.entity.VegetationRecord;
import com.greenpulse.exception.ResourceNotFoundException;
import com.greenpulse.repository.AlertRepository;
import com.greenpulse.repository.DistrictRepository;
import com.greenpulse.repository.VegetationRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AlertService {

    private final AlertRepository alertRepository;
    private final DistrictRepository districtRepository;
    private final VegetationRecordRepository vegetationRecordRepository;

    @Transactional
    public void generateAlerts() {
        List<District> districts = districtRepository.findAll();

        for (District district : districts) {
            List<VegetationRecord> records = vegetationRecordRepository
                    .findByDistrictIdOrderByYearAscMonthAsc(district.getId());

            if (records.size() < 2) continue;

            VegetationRecord current = records.get(records.size() - 1);
            VegetationRecord previous = records.get(records.size() - 2);

            if (current.getNdvi() >= previous.getNdvi()) continue;

            double pctChange = ((current.getNdvi() - previous.getNdvi()) / previous.getNdvi()) * 100;
            double absPct = Math.abs(pctChange);

            String severity;
            if (absPct > 15) severity = "HIGH";
            else if (absPct > 5) severity = "MEDIUM";
            else severity = "LOW";

            Alert alert = Alert.builder()
                    .district(district)
                    .previousNdvi(previous.getNdvi())
                    .currentNdvi(current.getNdvi())
                    .percentageChange(Math.round(pctChange * 100.0) / 100.0)
                    .severity(severity)
                    .build();

            alertRepository.save(alert);
        }
    }

    public List<AlertDTO> getAlertsByDistrict(Long districtId) {
        if (!districtRepository.existsById(districtId)) {
            throw new ResourceNotFoundException("District not found with id: " + districtId);
        }

        return alertRepository.findByDistrictIdOrderByAlertDateDesc(districtId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AlertDTO> getRecentAlerts(int limit) {
        return alertRepository.findAllWithDistrict(PageRequest.of(0, limit)).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private AlertDTO toDto(Alert alert) {
        return AlertDTO.builder()
                .id(alert.getId())
                .districtId(alert.getDistrict().getId())
                .districtName(alert.getDistrict().getDistrictName())
                .previousNdvi(alert.getPreviousNdvi())
                .currentNdvi(alert.getCurrentNdvi())
                .percentageChange(alert.getPercentageChange())
                .severity(alert.getSeverity())
                .alertDate(alert.getAlertDate())
                .build();
    }
}
