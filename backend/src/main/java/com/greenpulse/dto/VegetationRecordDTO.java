package com.greenpulse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(description = "Monthly NDVI vegetation record")
public class VegetationRecordDTO {
    @Schema(description = "Record ID")
    private Long id;

    @Schema(description = "Year of observation")
    private Integer year;

    @Schema(description = "Month of observation (1-12)")
    private Integer month;

    @Schema(description = "NDVI value (0.0 to 1.0)")
    private Double ndvi;
}
