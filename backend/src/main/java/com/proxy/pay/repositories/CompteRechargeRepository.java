package com.proxy.pay.repositories;



import com.proxy.pay.entities.CompteRechargeEntity;
import com.proxy.pay.entities.TypeRechargeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CompteRechargeRepository extends JpaRepository<CompteRechargeEntity, Long> {

    @Query("SELECT c FROM CompteRechargeEntity c WHERE c.xTypeRecharge = :typeRecharge")
    Optional<CompteRechargeEntity> findByXTypeRecharge(@Param("typeRecharge") TypeRechargeEntity typeRecharge);
}