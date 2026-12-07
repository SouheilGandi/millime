package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import com.proxy.pay.entities.MiseDispoHistEntity;
import org.springframework.data.jpa.repository.*;


public interface MiseDispoHistRepository extends JpaRepository<MiseDispoHistEntity,Long> {
   Optional <MiseDispoHistEntity> findFirstByMiseDispoHistOtp(String Code);

}