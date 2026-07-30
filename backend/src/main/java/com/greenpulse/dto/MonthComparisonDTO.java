package com.greenpulse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(description = "Month-over-month NDVI comparison")
public class MonthComparisonDTO {
    @Schema(description = "Previous month NDVI")
    private Double previousMonthNdvi;

    @Schema(description = "Current month NDVI")
    private Double currentMonthNdvi;

    @Schema(description = "Previous month label (e.g. May 2026)")
    private String previousMonthLabel;

    @Schema(description = "Current month label (e.g. Jun 2026)")
    private String currentMonthLabel;

    @Schema(description = "Absolute difference")
    private Double difference;

    @Schema(description = "Percentage change")
    private Double percentageChange;
}
