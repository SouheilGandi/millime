package com.proxy.pay.repositories;
import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;

import org.springframework.data.repository.query.Param;


public interface PMRepository extends JpaRepository<PMEntity,Long> {
// public interface PPRepository extends PagingAndSortingRepository <PPEntity, Long> {

    //List<PMEntity> findfByPmNoTel(String pmNoTel);
    List<PMEntity> findByPmRaisonSociale(@Param("nom") String name);


    PMEntity findByPmNoPieceIdentite(String pmNoPieceIdentite);

    PMEntity findByPmNoPieceIdentiteAndPieceIdentite(String pmNoPieceIdentite,PieceIdentiteEntity pieceIdentite);


    PMEntity findByPmNoPieceIdentiteAndPieceIdentite_PieceIdentiteCode(String pmNoPieceIdentite,  String pieceIdentiteCode);



    @Transactional
    @Modifying
    @Query("delete from PMEntity u where u.pmId in ?1")
    void deletePersonnemByIds(List<Long> ids);


	PMEntity findFirstByPmNoTel(String tel);
}