package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.PprEntity;


public interface PprRepository extends JpaRepository<PprEntity,Long> {
   Optional<PprEntity> findFirstByPprCode(String Code);

}