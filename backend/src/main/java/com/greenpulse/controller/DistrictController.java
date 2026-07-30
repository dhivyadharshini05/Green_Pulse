package com.greenpulse.controller;

import com.greenpulse.dto.*;
import com.greenpulse.mapper.VegetationRecordMapper;
import com.greenpulse.service.AlertService;
import com.greenpulse.service.AnalyticsService;
import com.greenpulse.service.DistrictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/districts")
@RequiredArgsConstructor
@Tag(name = "Districts", description = "Tamil Nadu district vegetation data APIs")
public class DistrictController {

    private final DistrictService districtService;
    private final AnalyticsService analyticsService;
    private final AlertService alertService;
    private final VegetationRecordMapper vegetationRecordMapper;

    @GetMapping
    @Operation(summary = "Get all districts with latest NDVI and status")
    public ResponseEntity<List<DistrictDTO>> getAllDistricts() {
        return ResponseEntity.ok(districtService.getAllDistricts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get district by ID")
    public ResponseEntity<DistrictDTO> getDistrict(@PathVariable Long id) {
        return ResponseEntity.ok(districtService.getDistrictById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search district by name")
    public ResponseEntity<DistrictDTO> searchDistrict(@RequestParam String name) {
        return ResponseEntity.ok(districtService.getDistrictByName(name));
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Get historical NDVI records for a district")
    public ResponseEntity<List<VegetationRecordDTO>> getHistory(@PathVariable Long id) {
        List<VegetationRecordDTO> records = districtService.getDistrictHistory(id).stream()
                .map(vegetationRecordMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(records);
    }

    @GetMapping("/{id}/month-comparison")
    @Operation(summary = "Get month-over-month NDVI comparison")
    public ResponseEntity<MonthComparisonDTO> getMonthComparison(@PathVariable Long id) {
        return ResponseEntity.ok(analyticsService.getMonthComparison(id));
    }

    @GetMapping("/{id}/year-comparison")
    @Operation(summary = "Get year-over-year NDVI comparison")
    public ResponseEntity<YearComparisonDTO> getYearComparison(@PathVariable Long id) {
        return ResponseEntity.ok(analyticsService.getYearComparison(id));
    }

    @GetMapping("/{id}/alerts")
    @Operation(summary = "Get alert history for a district")
    public ResponseEntity<List<AlertDTO>> getAlerts(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.getAlertsByDistrict(id));
    }

    @GetMapping("/{id}/summary")
    @Operation(summary = "Get environmental summary for a district")
    public ResponseEntity<EnvironmentalSummaryDTO> getSummary(@PathVariable Long id) {
        return ResponseEntity.ok(analyticsService.getEnvironmentalSummary(id));
    }
}
