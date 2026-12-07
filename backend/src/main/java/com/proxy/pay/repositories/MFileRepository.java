package com.proxy.pay.repositories;

import com.proxy.pay.entities.MFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MFileRepository extends JpaRepository<MFileEntity, Long> {

    List<MFileEntity> findByFileNameContaining(String fileName);

    List<MFileEntity> findByInstitutionCode(String institutionCode);

    List<MFileEntity> findByValid(boolean valid);

    List<MFileEntity> findByStatus(String status);
    boolean existsByFileName(String fileName);  // ← ADD THIS

    @Query("SELECT f FROM MFileEntity f WHERE f.startTime BETWEEN :startDate AND :endDate")
    List<MFileEntity> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);

    @Query("SELECT f FROM MFileEntity f WHERE f.fileName = :fileName ORDER BY f.createdAt DESC")
    List<MFileEntity> findLatestByFileName(@Param("fileName") String fileName);

    @Query("SELECT COUNT(f) FROM MFileEntity f WHERE f.valid = false AND f.createdAt >= :since")
    long countFailedFilesSince(@Param("since") LocalDateTime since);

    @Query("SELECT SUM(f.totalCalculatedDebit) FROM MFileEntity f WHERE f.valid = true AND f.createdAt BETWEEN :start AND :end")
    BigDecimal sumDebitByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT SUM(f.totalCalculatedCredit) FROM MFileEntity f WHERE f.valid = true AND f.createdAt BETWEEN :start AND :end")
    BigDecimal sumCreditByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}