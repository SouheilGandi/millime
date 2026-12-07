package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.WalletEntity;






public interface WalletRepository extends JpaRepository<WalletEntity,Long> {
// public interface ActiviteRepository extends PagingAndSortingRepository <ActiviteEntity, Long> {
   List<WalletEntity> findByWalletNo(String walletNo);

   WalletEntity findFirstByCompte(CompteEntity compte);
   WalletEntity findFirstByWalletNoTelGestion(String tel);


   WalletEntity findFirstByWalletNoTelGestionAndStatutWallet_StatutWalletCodeNot(String tel,String
   StatutWalletCode );

   WalletEntity findFirstByWalletNoTelGestionAndStatutWallet_StatutWalletCode(String tel,String
   StatutWalletCode );

   WalletEntity findFirstByWalletEmailGestion(String email);
   
}