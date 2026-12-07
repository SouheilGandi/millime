package com.proxy.pay.services.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.IndicCompteEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.entities.CompteIndicCompteYEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.IndicCompteRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.repositories.CompteIndicCompteYRepository;
import com.proxy.pay.services.CompteIndicCompteYService;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Service
public class CompteIndicCompteYServiceImpl implements CompteIndicCompteYService {

    @Autowired
    private CompteIndicCompteYRepository indicCompteYRepository;

    @Autowired
    private IndicCompteRepository indicCompteRepository;

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private WalletRepository walletRepository;

    private String entityName = "indicCompteY";

    @Override
    public CompteIndicCompteYEntity create(CompteIndicCompteYEntity entity) throws Exception {
        return indicCompteYRepository.save(entity);
    }

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public CompteIndicCompteYEntity addFereignKPP(Long indicCompteId, Long compteId, Long indicCompteYId) throws Exception {
        IndicCompteEntity indicCompte = null;
        CompteEntity compte;
        CompteIndicCompteYEntity indicCompteY = null;

        try {
            Optional<IndicCompteEntity> indicCompteOpt = indicCompteRepository.findById(indicCompteId);
            if (!indicCompteOpt.isPresent())
                throw new Exception("Unable to find IndicCompte with id " + indicCompteId);

            Optional<CompteEntity> compteOpt = compteRepository.findById(compteId);
            if (!compteOpt.isPresent())
                throw new Exception("Unable to find compte with id " + compteId);

            indicCompte = indicCompteOpt.get();
            compte = compteOpt.get();

            WalletEntity wallet = walletRepository.findFirstByCompte(compte);
            if (wallet == null) {
                throw new Exception("No wallet found for compte with id " + compteId);
            }

            Optional<CompteIndicCompteYEntity> indicCompteYOpt = indicCompteYRepository.findById(indicCompteYId);
            if (!indicCompteYOpt.isPresent()) {
                throw new Exception("Unable to find CompteIndicCompteY with id " + indicCompteYId);
            }
            indicCompteY = indicCompteYOpt.get();

            indicCompteY.setIndicCompte(indicCompte);
            indicCompteY.setWallet(wallet);

            // Save the updated entity
            indicCompteY = indicCompteYRepository.save(indicCompteY);

        } catch (SQLException sqlException) {
            System.out.println(sqlException.getMessage());
            throw new Exception("SQL Exception occurred: " + sqlException.getMessage());
        }

        return indicCompteY;
    }

    @Override
    public CompteIndicCompteYEntity update(Long id, CompteIndicCompteYEntity entity) throws Exception {
        if (!indicCompteYRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);

        entity.setCompteIndicCompteYId(id);
        return indicCompteYRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
            if (!indicCompteYRepository.findById(id).isPresent())
                throw new Exception("Unable to find " + entityName + " with id " + id);
            indicCompteYRepository.deleteById(id);
            return true;
        } catch (DataIntegrityViolationException e) {
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {
        indicCompteYRepository.deleteCompteIndicCompteYByIds(Arrays.asList(ids));
        return true;
    }

    @Override
    public CompteIndicCompteYEntity getOne(Long id) throws Exception {
        Optional<CompteIndicCompteYEntity> entity = indicCompteYRepository.findById(id);
        if (!entity.isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return entity.get();
    }

    @Override
    public List<CompteIndicCompteYEntity> getAll() {
        List<CompteIndicCompteYEntity> listCompteIndicCompteY = new ArrayList<>();
        indicCompteYRepository.findAll().forEach(listCompteIndicCompteY::add);
        return listCompteIndicCompteY;
    }

    @Override
    public Page<CompteIndicCompteYEntity> getAll(Pageable pageable) {
        Page<CompteIndicCompteYEntity> profPage = indicCompteYRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    // ========== NEW METHODS FOR THE COMPONENT ==========

    @Override
    public List<CompteIndicCompteYEntity> findByWallet(WalletEntity wallet) {
        if (wallet == null) {
            return new ArrayList<>();
        }
        return indicCompteYRepository.findByWallet(wallet);
    }

    @Override
    public List<CompteIndicCompteYEntity> findByIndicCompte(IndicCompteEntity indicCompte) {
        if (indicCompte == null) {
            return new ArrayList<>();
        }
        return indicCompteYRepository.findByIndicCompte(indicCompte);
    }

    @Override
    public Optional<CompteIndicCompteYEntity> findByWalletAndIndicCompteCode(WalletEntity wallet, String indicCompteCode) {
        if (wallet == null || indicCompteCode == null || indicCompteCode.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(
                indicCompteYRepository.findFirstByWalletAndIndicCompte_IndicCompteCode(wallet, indicCompteCode)
        );
    }

    @Override
    public List<CompteIndicCompteYEntity> searchByCriteria(String infoLibre, LocalDate startDate,
                                                           LocalDate endDate, Long indicCompteId) {
        return indicCompteYRepository.findAll((Root<CompteIndicCompteYEntity> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (infoLibre != null && !infoLibre.isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("compteIndicCompteYInfoLibre")),
                        "%" + infoLibre.toLowerCase() + "%"));
            }

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("compteIndicCompteDate"), startDate));
            }

            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("compteIndicCompteDate"), endDate));
            }

            if (indicCompteId != null) {
                predicates.add(cb.equal(root.get("indicCompte").get("indicCompteId"), indicCompteId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        });
    }

    @Override
    public BigDecimal getTotalValueByWallet(WalletEntity wallet) {
        if (wallet == null) {
            return BigDecimal.ZERO;
        }
        List<CompteIndicCompteYEntity> entities = indicCompteYRepository.findByWallet(wallet);
        return entities.stream()
                .map(CompteIndicCompteYEntity::getCompteIndicCompteValeur)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Page<CompteIndicCompteYEntity> getAllPaginated(Pageable pageable) {
        return indicCompteYRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public CompteIndicCompteYEntity createOrUpdate(WalletEntity wallet, IndicCompteEntity indicCompte,
                                                   BigDecimal valeur, String infoLibre) throws Exception {

        if (wallet == null || indicCompte == null) {
            throw new Exception("Wallet and IndicCompte cannot be null");
        }

        // Check if entry already exists for this wallet and indicator
        Optional<CompteIndicCompteYEntity> existingOpt = indicCompteYRepository.findByWalletAndIndicCompte(wallet, indicCompte);

        if (existingOpt.isPresent()) {
            // Update existing
            CompteIndicCompteYEntity existing = existingOpt.get();
            existing.setCompteIndicCompteValeur(valeur);
            existing.setCompteIndicCompteYInfoLibre(infoLibre);
            existing.setCompteIndicCompteDate(LocalDate.now());
            existing.setSysAction("UPDATE");
            existing.setSysDate(LocalDate.now());
            return indicCompteYRepository.save(existing);
        } else {
            // Create new
            CompteIndicCompteYEntity newEntity = CompteIndicCompteYEntity.builder()
                    .wallet(wallet)
                    .indicCompte(indicCompte)
                    .compteIndicCompteValeur(valeur)
                    .compteIndicCompteYInfoLibre(infoLibre)
                    .compteIndicCompteDate(LocalDate.now())
                    .SysUser("SYSTEM")
                    .SysAction("CREATE")
                    .SysDate(LocalDate.now())
                    .build();
            return indicCompteYRepository.save(newEntity);
        }
    }

    @Override
    @Transactional
    public void deleteByWallet(WalletEntity wallet) throws Exception {
        if (wallet == null) {
            throw new Exception("Wallet cannot be null");
        }
        List<CompteIndicCompteYEntity> entities = indicCompteYRepository.findByWallet(wallet);
        indicCompteYRepository.deleteAll(entities);
    }

    /**
     * NEW METHOD: Get by phone number directly
     */
    @Override
    public List<CompteIndicCompteYEntity> findByPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return new ArrayList<>();
        }

        // First, find the wallet by phone number
        WalletEntity wallet = walletRepository.findFirstByWalletNoTelGestion(phoneNumber);
        if (wallet == null) {
            return new ArrayList<>();
        }

        // Then get all compte indic compte Y for this wallet
        return indicCompteYRepository.findByWallet(wallet);
    }

    /**
     * NEW METHOD: Get by wallet phone number with statistics
     */
    public Map<String, Object> getByPhoneNumberWithStats(String phoneNumber) {
        Map<String, Object> result = new HashMap<>();

        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "Phone number is required");
            return result;
        }

        try {
            // Find wallet
            WalletEntity wallet = walletRepository.findFirstByWalletNoTelGestion(phoneNumber);
            if (wallet == null) {
                result.put("success", false);
                result.put("message", "Wallet not found for phone number: " + phoneNumber);
                return result;
            }

            // Get compte indic compte Y data
            List<CompteIndicCompteYEntity> indicCompteYs = indicCompteYRepository.findByWallet(wallet);

            // Calculate statistics
            Map<String, Object> stats = getWalletStatistics(wallet);

            // Prepare response
            result.put("success", true);
            result.put("walletInfo", wallet);
            result.put("indicCompteYs", indicCompteYs);
            result.put("totalRecords", indicCompteYs.size());
            result.put("statistics", stats);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error fetching data: " + e.getMessage());
        }

        return result;
    }

    /**
     * Get statistics for a wallet
     */
    public Map<String, Object> getWalletStatistics(WalletEntity wallet) {
        List<CompteIndicCompteYEntity> entities = indicCompteYRepository.findByWallet(wallet);

        if (entities.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Object> stats = new HashMap<>();

        // Total value
        BigDecimal total = entities.stream()
                .map(CompteIndicCompteYEntity::getCompteIndicCompteValeur)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalValue", total);

        // Average value
        BigDecimal average = entities.isEmpty() ? BigDecimal.ZERO :
                total.divide(BigDecimal.valueOf(entities.size()), 3, RoundingMode.HALF_UP);
        stats.put("averageValue", average);

        // Count by indicator
        Map<String, Long> countByIndicator = entities.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getIndicCompte() != null ? e.getIndicCompte().getIndicCompteCode() : "UNKNOWN",
                        Collectors.counting()
                ));
        stats.put("countByIndicator", countByIndicator);

        // Value by indicator
        Map<String, BigDecimal> valueByIndicator = entities.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getIndicCompte() != null ? e.getIndicCompte().getIndicCompteCode() : "UNKNOWN",
                        Collectors.mapping(
                                CompteIndicCompteYEntity::getCompteIndicCompteValeur,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));
        stats.put("valueByIndicator", valueByIndicator);

        // Recent entries (last 30 days)
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        long recentCount = entities.stream()
                .filter(e -> e.getCompteIndicCompteDate() != null &&
                        e.getCompteIndicCompteDate().isAfter(thirtyDaysAgo))
                .count();
        stats.put("recentEntriesCount", recentCount);

        // Oldest and newest dates
        Optional<LocalDate> oldestDate = entities.stream()
                .map(CompteIndicCompteYEntity::getCompteIndicCompteDate)
                .filter(Objects::nonNull)
                .min(LocalDate::compareTo);
        Optional<LocalDate> newestDate = entities.stream()
                .map(CompteIndicCompteYEntity::getCompteIndicCompteDate)
                .filter(Objects::nonNull)
                .max(LocalDate::compareTo);

        oldestDate.ifPresent(date -> stats.put("oldestDate", date));
        newestDate.ifPresent(date -> stats.put("newestDate", date));

        return stats;
    }
}