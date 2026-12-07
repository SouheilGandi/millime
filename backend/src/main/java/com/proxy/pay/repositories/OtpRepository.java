package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.OtpEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface OtpRepository extends JpaRepository<OtpEntity,Long> {
// public interface OtpRepository extends PagingAndSortingRepository <OtpEntity, Long> {
   OtpEntity findFirstByOtpNoAndWallet_WalletNoTelGestion   (String otp,String noTelGest);
   List<OtpEntity> findByWallet_WalletNoTelGestion   (String noTelGest);



   

   @Transactional
   @Modifying
   @Query("delete from OtpEntity u where u.otpId in ?1")
   void deleteOtpByIds(List<Long> ids);
}