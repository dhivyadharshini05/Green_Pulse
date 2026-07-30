package com.greenpulse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(description = "District ranking entry")
public class DistrictRankingDTO {
    @Schema(description = "District ID")
    private Long districtId;

    @Schema(description = "District name")
    private String districtName;

    @Schema(description = "NDVI value or change percentage depending on ranking type")
    private Double value;
}
