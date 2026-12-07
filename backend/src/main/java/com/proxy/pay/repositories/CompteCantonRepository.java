package com.proxy.pay.repositories;

import com.proxy.pay.entities.CompteCantonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface CompteCantonRepository extends JpaRepository<CompteCantonEntity, Long> {

    Optional<CompteCantonEntity> findByCompteCantonRibAndCompteCantonDate(String rib, String date);

    @Query("SELECT c FROM CompteCantonEntity c WHERE c.compteCantonDate = :date ORDER BY c.sysDateTime DESC LIMIT 1")
    Optional<CompteCantonEntity> findLatestByDate(@Param("date") String date);
}