package com.greenpulse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(description = "Year-over-year NDVI comparison for same month")
public class YearComparisonDTO {
    @Schema(description = "Previous year NDVI")
    private Double previousYearNdvi;

    @Schema(description = "Current year NDVI")
    private Double currentYearNdvi;

    @Schema(description = "Previous year label (e.g. Jun 2025)")
    private String previousYearLabel;

    @Schema(description = "Current year label (e.g. Jun 2026)")
    private String currentYearLabel;

    @Schema(description = "Month name")
    private String monthName;

    @Schema(description = "Absolute difference")
    private Double difference;

    @Schema(description = "Percentage change")
    private Double percentageChange;
}
