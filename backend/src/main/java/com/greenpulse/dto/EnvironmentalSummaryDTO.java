package com.greenpulse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(description = "Environmental summary for a district")
public class EnvironmentalSummaryDTO {
    @Schema(description = "District name")
    private String districtName;

    @Schema(description = "Latest NDVI value")
    private Double latestNdvi;

    @Schema(description = "Trend status: IMPROVING, STABLE, DECLINING")
    private String trend;

    @Schema(description = "Month-over-month percentage change")
    private Double monthOverMonthChange;

    @Schema(description = "Year-over-year percentage change")
    private Double yearOverYearChange;

    @Schema(description = "Alert severity: LOW, MEDIUM, HIGH, or NONE")
    private String alertSeverity;
}
