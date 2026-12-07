package com.proxy.pay.repositories;

import com.proxy.pay.entities.CompteIndicHistEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompteIndicHistRepository extends JpaRepository<CompteIndicHistEntity, Long> {

    /**
     * Check if a historical record already exists for the given date, rib, and indic code
     */
    @Query("SELECT COUNT(h) > 0 FROM CompteIndicHistEntity h WHERE " +
            "h.compteIndicHistDate = :date AND " +
            "h.compteRib = :rib AND " +
            "h.indicCompteCode = :indicCode")
    boolean existsByCompteIndicHistDateAndCompteRibAndIndicCompteCode(
            @Param("date") String date,
            @Param("rib") String rib,
            @Param("indicCode") String indicCode);


    List<CompteIndicHistEntity> findByCompteIndicHistDateBetween(
            String startDate, String endDate);
    @Query("SELECT COUNT(h) FROM CompteIndicHistEntity h WHERE h.compteIndicHistDate = :date")
    long countByCompteIndicHistDate(@Param("date") String date);
    @Query("SELECT h FROM CompteIndicHistEntity h WHERE " +
            "h.compteIndicHistDate = :date AND " +
            "(h.indicCompteCode = 'SOLDE_CLI' OR h.indicCompteCode = 'solde_cli')")
    List<CompteIndicHistEntity> findSoldeCliByDate(@Param("date") String date);
}