package com.greenpulse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(description = "Tamil Nadu district information")
public class DistrictDTO {
    @Schema(description = "District ID")
    private Long id;

    @Schema(description = "District name")
    private String districtName;

    @Schema(description = "Latitude")
    private Double latitude;

    @Schema(description = "Longitude")
    private Double longitude;

    @Schema(description = "Latest available NDVI value")
    private Double latestNdvi;

    @Schema(description = "Trend status: IMPROVING, STABLE, or DECLINING")
    private String trendStatus;

    @Schema(description = "Alert status: LOW, MEDIUM, HIGH, or NONE")
    private String alertStatus;

    @Schema(description = "Percentage NDVI change between last 2 records")
    private Double percentageChange;
}
