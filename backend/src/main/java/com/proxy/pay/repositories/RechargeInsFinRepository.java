package com.proxy.pay.repositories;

import com.proxy.pay.entities.RechargeInsFinEntity;
import com.proxy.pay.entities.TypeRechargeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RechargeInsFinRepository extends JpaRepository<RechargeInsFinEntity, Long> {

    @Query("SELECT b FROM RechargeInsFinEntity b " +
            "WHERE b.xTypeRecharge = :typeRecharge " +
            "AND b.zRechargeInsFinNbrTicket > b.zRechargeInsFinSold " +
            "ORDER BY b.zRechargeInsFinDate ASC, b.zRechargeInsFinId ASC")
    List<RechargeInsFinEntity> findBatchesWithAvailableTickets(@Param("typeRecharge") TypeRechargeEntity typeRecharge);
}
