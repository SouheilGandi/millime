package com.proxy.pay.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.proxy.pay.models.CompteIndicCompteYModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.proxy.pay.entities.CompteIndicCompteYEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.entities.IndicCompteEntity;

public interface CompteIndicCompteYService extends BaseService<CompteIndicCompteYEntity, CompteIndicCompteYModel,Long> {

    CompteIndicCompteYEntity create(CompteIndicCompteYEntity entity) throws Exception;

    CompteIndicCompteYEntity update(Long id, CompteIndicCompteYEntity entity) throws Exception;

    boolean delete(Long id) throws Exception;

    boolean deleteIDS(Long[] ids) throws Exception;

    CompteIndicCompteYEntity getOne(Long id) throws Exception;

    List<CompteIndicCompteYEntity> getAll();

    Page<CompteIndicCompteYEntity> getAll(Pageable pageable);

    CompteIndicCompteYEntity addFereignKPP(Long indicCompteId, Long compteId, Long indicCompteYId) throws Exception;

    // New methods for the component

    /**
     * Find all CompteIndicCompteYEntity for a specific wallet
     */
    List<CompteIndicCompteYEntity> findByWallet(WalletEntity wallet);

    /**
     * Find all CompteIndicCompteYEntity for a specific indicator
     */
    List<CompteIndicCompteYEntity> findByIndicCompte(IndicCompteEntity indicCompte);

    /**
     * Get CompteIndicCompteYEntity by wallet and indicator code
     */
    Optional<CompteIndicCompteYEntity> findByWalletAndIndicCompteCode(WalletEntity wallet, String indicCompteCode);

    /**
     * Search by criteria
     */
    List<CompteIndicCompteYEntity> searchByCriteria(String infoLibre, LocalDate startDate,
                                                    LocalDate endDate, Long indicCompteId);

    /**
     * Get total value for a wallet
     */
    BigDecimal getTotalValueByWallet(WalletEntity wallet);

    /**
     * Get all with pagination (different from existing getAll with Pageable)
     */
    Page<CompteIndicCompteYEntity> getAllPaginated(Pageable pageable);

    /**
     * Create or update CompteIndicCompteYEntity for a wallet and indicator
     */
    CompteIndicCompteYEntity createOrUpdate(WalletEntity wallet, IndicCompteEntity indicCompte,
                                            BigDecimal valeur, String infoLibre) throws Exception;

    /**
     * Delete all CompteIndicCompteYEntity for a wallet
     */
    void deleteByWallet(WalletEntity wallet) throws Exception;

    List<CompteIndicCompteYEntity> findByPhoneNumber(String phoneNumber);
}