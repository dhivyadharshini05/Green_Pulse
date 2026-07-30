package com.greenpulse.repository;

import com.greenpulse.entity.VegetationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VegetationRecordRepository extends JpaRepository<VegetationRecord, Long> {

    List<VegetationRecord> findByDistrictIdOrderByYearAscMonthAsc(Long districtId);

    Optional<VegetationRecord> findByDistrictIdAndYearAndMonth(Long districtId, Integer year, Integer month);

    @Query("SELECT vr FROM VegetationRecord vr WHERE vr.district.id = :districtId ORDER BY vr.year DESC, vr.month DESC")
    List<VegetationRecord> findLatestByDistrictId(@Param("districtId") Long districtId);

    @Query("SELECT vr FROM VegetationRecord vr JOIN FETCH vr.district ORDER BY vr.year DESC, vr.month DESC")
    List<VegetationRecord> findAllLatestWithDistrict();

    @Query("SELECT vr FROM VegetationRecord vr WHERE vr.district.id = :districtId AND vr.year = :year ORDER BY vr.month ASC")
    List<VegetationRecord> findByDistrictIdAndYear(@Param("districtId") Long districtId, @Param("year") Integer year);

    @Query("SELECT vr FROM VegetationRecord vr WHERE vr.year = :year AND vr.month = :month ORDER BY vr.ndvi DESC")
    List<VegetationRecord> findByYearAndMonthOrderByNdviDesc(@Param("year") Integer year, @Param("month") Integer month);

    @Query("SELECT vr FROM VegetationRecord vr WHERE vr.district.id = :districtId AND " +
           "((vr.year = :year1 AND vr.month = :month1) OR (vr.year = :year2 AND vr.month = :month2))")
    List<VegetationRecord> findTwoRecords(@Param("districtId") Long districtId,
                                          @Param("year1") Integer year1,
                                          @Param("month1") Integer month1,
                                          @Param("year2") Integer year2,
                                          @Param("month2") Integer month2);
}
