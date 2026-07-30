package com.greenpulse.repository;

import com.greenpulse.entity.Alert;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByDistrictIdOrderByAlertDateDesc(Long districtId);

    @Query("SELECT a FROM Alert a JOIN FETCH a.district ORDER BY a.alertDate DESC")
    List<Alert> findAllWithDistrict(Pageable pageable);
}
