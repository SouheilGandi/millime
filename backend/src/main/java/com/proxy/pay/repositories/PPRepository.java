package com.proxy.pay.repositories;
import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.proxy.pay.entities.PPEntity;

import org.springframework.data.repository.query.Param;


public interface PPRepository extends JpaRepository<PPEntity,Long> {
// public interface PPRepository extends PagingAndSortingRepository <PPEntity, Long> {
    List<PPEntity> findByPpNom(@Param("nom") String name);

    PPEntity findByPpNoPieceIdentite(String ppNoPieceIdentite);
    PPEntity findFirstByPpNoTelMobile(String ppNoTelMobile);

    PPEntity findByPpNoPieceIdentiteAndPieceIdentite_PieceIdentiteCode(String ppNoPieceIdentite,
    String pieceIdentiteCode);


    @Transactional
    @Modifying
    @Query("delete from PPEntity u where u.ppId in ?1")
    void deletePersonnepByIds(List<Long> ids);
}