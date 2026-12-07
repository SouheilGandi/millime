package com.proxy.pay.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.MiseDispoEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface MiseDispoRepository extends JpaRepository<MiseDispoEntity,Long> {


   Optional <MiseDispoEntity> findFirstByMiseDispoOtp(String Code);
   
}