package com.proxy.pay.repositories;


import com.proxy.pay.entities.RechargeClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RechargeClientRepository extends JpaRepository<RechargeClientEntity, Long> {
}