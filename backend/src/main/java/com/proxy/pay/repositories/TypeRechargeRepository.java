package com.proxy.pay.repositories;

import com.proxy.pay.entities.TypeRechargeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface TypeRechargeRepository extends JpaRepository<TypeRechargeEntity, Long> {

    @Query("SELECT t FROM TypeRechargeEntity t " +
            "WHERE t.xTypeRechargeTelecomOp = :telecomOp " +
            "AND t.xTypeRechargeCategorie = :categorie " +
            "AND t.xTypeRechargeValeurUnitFace = :valeurUnitFace")
    Optional<TypeRechargeEntity> findByTelecomOpAndCategorieAndValeurUnitFace(
            @Param("telecomOp") String telecomOp,
            @Param("categorie") String categorie,
            @Param("valeurUnitFace") BigDecimal valeurUnitFace);
}