package com.greenpulse.controller;

import com.greenpulse.dto.AlertDTO;
import com.greenpulse.dto.DistrictRankingDTO;
import com.greenpulse.service.AlertService;
import com.greenpulse.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rankings")
@RequiredArgsConstructor
@Tag(name = "Rankings", description = "District ranking and comparison APIs")
public class RankingController {

    private final AnalyticsService analyticsService;
    private final AlertService alertService;

    @GetMapping("/top-improving")
    @Operation(summary = "Get top 5 improving districts")
    public ResponseEntity<List<DistrictRankingDTO>> getTopImproving() {
        return ResponseEntity.ok(analyticsService.getTopImproving());
    }

    @GetMapping("/top-declining")
    @Operation(summary = "Get top 5 declining districts")
    public ResponseEntity<List<DistrictRankingDTO>> getTopDeclining() {
        return ResponseEntity.ok(analyticsService.getTopDeclining());
    }

    @GetMapping("/highest-ndvi")
    @Operation(summary = "Get top 5 highest NDVI districts")
    public ResponseEntity<List<DistrictRankingDTO>> getHighestNdvi() {
        return ResponseEntity.ok(analyticsService.getHighestNdvi());
    }

    @GetMapping("/lowest-ndvi")
    @Operation(summary = "Get top 5 lowest NDVI districts")
    public ResponseEntity<List<DistrictRankingDTO>> getLowestNdvi() {
        return ResponseEntity.ok(analyticsService.getLowestNdvi());
    }

    @GetMapping("/alerts")
    @Operation(summary = "Get recent alerts")
    public ResponseEntity<List<AlertDTO>> getRecentAlerts(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(alertService.getRecentAlerts(limit));
    }
}
