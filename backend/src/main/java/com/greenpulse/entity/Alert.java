package com.greenpulse.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id", nullable = false)
    private District district;

    @Column(name = "previous_ndvi", nullable = false)
    private Double previousNdvi;

    @Column(name = "current_ndvi", nullable = false)
    private Double currentNdvi;

    @Column(name = "percentage_change", nullable = false)
    private Double percentageChange;

    @Column(nullable = false, length = 20)
    private String severity;

    @Column(name = "alert_date")
    private LocalDateTime alertDate;

    @PrePersist
    protected void onCreate() {
        alertDate = LocalDateTime.now();
    }
}
