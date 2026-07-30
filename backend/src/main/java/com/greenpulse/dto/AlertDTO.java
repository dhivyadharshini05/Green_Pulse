package com.greenpulse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(description = "Vegetation decline alert")
public class AlertDTO {
    @Schema(description = "Alert ID")
    private Long id;

    @Schema(description = "District ID")
    private Long districtId;

    @Schema(description = "District name")
    private String districtName;

    @Schema(description = "Previous month NDVI")
    private Double previousNdvi;

    @Schema(description = "Current month NDVI")
    private Double currentNdvi;

    @Schema(description = "Percentage change (negative indicates decline)")
    private Double percentageChange;

    @Schema(description = "Severity level: LOW, MEDIUM, HIGH")
    private String severity;

    @Schema(description = "Alert generation date")
    private LocalDateTime alertDate;
}
