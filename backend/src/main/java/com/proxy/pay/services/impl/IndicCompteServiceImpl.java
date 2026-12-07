package com.proxy.pay.services.impl;

import java.time.LocalDate;
import java.util.*;


import com.proxy.pay.entities.IndicCompteEntity;
import com.proxy.pay.entities.ModeCloCompteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.IndicCompteRepository;
import com.proxy.pay.repositories.ModeCloCompteRepository;
import com.proxy.pay.services.IndicCompteService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class IndicCompteServiceImpl implements IndicCompteService , UniquenessService <IndicCompteEntity, IndicCompteRepository>{

    @Autowired
    private IndicCompteRepository indicCompteRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "indicCompte" ;


    @Override
    public IndicCompteEntity create(IndicCompteEntity entity) throws Exception {
        // 1. Validate uniqueness (existing code)
        validateUniqueFields(entity, indicCompteRepository, Map.of(
                "indicCompteCode", "findByIndicCompteCode"
        ), entityName);

        // 2. Set audit fields
        setAuditFields(entity, "CREATE");

        // 3. Save (entity validation will handle master/detail rules)
        return indicCompteRepository.save(entity);
    }

    // ========== UPDATE ==========
    @Override
    public IndicCompteEntity update(Long id, IndicCompteEntity entity) throws Exception {
        // 1. Check if entity exists and not deleted
        IndicCompteEntity existing = indicCompteRepository.findActiveById(id)
                .orElseThrow(() -> new Exception("Unable to find " + entityName + " with id " + id));

        // 2. Check if it's a regulator indicator (cannot modify)
        if (existing.getIndicCompteBoolRegulateur() == 'O') { // OUI
            throw new MimException("CRUD", 5, "Cannot modify regulator indicator");
        }

        // 3. Check if it's referenced as master (cannot change master to detail)
        if (indicCompteRepository.existsAsMasterReference(id) &&
                entity.getIndicCompteBoolMaitreDetail() == 'D') {
            throw new MimException("CRUD", 6,
                    "Cannot change master to detail when referenced by other indicators");
        }

        // 4. Validate uniqueness on update
        validateUniqueFieldsOnUpdate(id, entity, indicCompteRepository, Map.of(
                "indicCompteCode", "findByIndicCompteCode"
        ), entityName);

        // 5. Preserve existing fields that shouldn't change
        entity.setIndicCompteId(id);
        entity.setDeleted(existing.getDeleted()); // Keep deletion status
        entity.setSysUser(existing.getSysUser());
        entity.setSysDate(existing.getSysDate());

        // 6. Set audit fields for update
        setAuditFields(entity, "UPDATE");

        // 7. Save
        return indicCompteRepository.save(entity);
    }

    // ========== DELETE (Single) ==========
    @Override
    public boolean delete(Long id) throws Exception {
        // 1. Check if entity exists and not deleted
        IndicCompteEntity entity = indicCompteRepository.findActiveById(id)
                .orElseThrow(() -> new Exception("Unable to find " + entityName + " with id " + id));

        // 2. Apply business rules from your document
        validateDeletionRules(entity);

        try {
            // 3. Perform logical deletion (triggering @SQLDelete)
            indicCompteRepository.delete(entity);
            return true;
        } catch (DataIntegrityViolationException e) {
            // 4. Catch constraint violation
            throw new MimException("CRUD", 3,
                    "Cannot delete indicator referenced by other entities");
        }
    }

    // ========== BULK DELETE ==========
    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {
        // This method needs to be updated for logical deletion
        // Currently it does physical deletion - we should change it

        List<Long> idList = Arrays.asList(ids);
        List<String> errors = new ArrayList<>();
        int successCount = 0;

        for (Long id : idList) {
            try {
                // Use our logical delete method
                if (delete(id)) {
                    successCount++;
                }
            } catch (Exception e) {
                errors.add("ID " + id + ": " + e.getMessage());
            }
        }

        if (!errors.isEmpty()) {
            String errorMsg = "Completed with errors. Success: " + successCount +
                    ", Failed: " + errors.size() + ". Errors: " + String.join("; ", errors);
            throw new Exception(errorMsg);
        }

        return true;
    }

    // ========== GET ONE ==========
    @Override
    public IndicCompteEntity getOne(Long id) throws Exception {
        // Only return non-deleted entities
        return indicCompteRepository.findActiveById(id)
                .orElseThrow(() -> new Exception("Unable to find " + entityName + " with id " + id));
    }

    // ========== GET ALL ==========
    @Override
    public List<IndicCompteEntity> getAll() {
        // Automatically filters deleted records (thanks to @Where clause)
        return indicCompteRepository.findAll();
    }

    // ========== PAGED GET ALL ==========
    @Override
    public Page<IndicCompteEntity> getAll(Pageable pageable) {
        Page<IndicCompteEntity> profPage = indicCompteRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    // ========== NEW METHODS FOR MASTER-DETAIL ==========

    /**
     * Get all master indicators (for dropdown in UI)
     */
    public List<IndicCompteEntity> getMasterIndicators() {
        return indicCompteRepository.findAllWithRelations();
    }

    /**
     * Get detail indicators for a specific master
     */
    public List<IndicCompteEntity> getDetailIndicators(Long masterId) throws Exception {
        // Verify master exists
        indicCompteRepository.findActiveById(masterId)
                .orElseThrow(() -> new Exception("Master indicator not found with id " + masterId));

        return indicCompteRepository.findDetailIndicatorsByMasterId(masterId);
    }

    /**
     * Create detail indicator with master reference
     */
    public IndicCompteEntity createDetailIndicator(IndicCompteEntity detail, Long masterId) throws Exception {
        // 1. Find master
        IndicCompteEntity master = indicCompteRepository.findActiveById(masterId)
                .orElseThrow(() -> new Exception("Master indicator not found with id " + masterId));

        // 2. Verify master is actually a master
        if (master.getIndicCompteBoolMaitreDetail() != 'M') {
            throw new Exception("Selected indicator is not a master");
        }
  
        // 3. Set master reference
        detail.setMasterIndicator(master);
        detail.setIndicCompteBoolMaitreDetail('D');

        // 4. Create using existing method
        return create(detail);
    }

    /**
     * Find indicators by type (M/D)
     */
    public List<IndicCompteEntity> findByIndicCompteBoolMaitreDetail(Character type) {
        return indicCompteRepository.findByIndicCompteBoolMaitreDetail(type);
    }

    /**
     * Restore a logically deleted indicator
     */
    public boolean restoreIndicator(Long id) throws Exception {
        // 1. Find indicator including deleted ones
        IndicCompteEntity entity = indicCompteRepository.findByIdIncludingDeleted(id)
                .orElseThrow(() -> new Exception("Indicator not found with id " + id));

        // 2. Check if already active
        if (Boolean.FALSE.equals(entity.getDeleted())) {
            throw new Exception("Indicator is already active");
        }

        // 3. Check if master still exists (for details)
        if (entity.isDetail() && entity.getMasterIndicator() != null) {
            // Check if master is still active
            Optional<IndicCompteEntity> masterOpt = indicCompteRepository.findActiveById(
                    entity.getMasterIndicator().getIndicCompteId());

            if (masterOpt.isEmpty() || !masterOpt.get().isMaster()) {
                throw new Exception("Master indicator no longer exists or is not a master");
            }
        }

        // 4. Restore
        entity.setDeleted(false);
        setAuditFields(entity, "RESTORE");
        indicCompteRepository.save(entity);

        return true;
    }

    /**
     * Get logically deleted indicators (for admin view)
     */
    public List<IndicCompteEntity> getDeletedIndicators() {
        // We need to bypass the @Where clause to get deleted records
        List<IndicCompteEntity> all = indicCompteRepository.findAll();
        List<IndicCompteEntity> deleted = new ArrayList<>();

        for (IndicCompteEntity entity : all) {
            // Manually check deleted flag since @Where filters them out
            if (Boolean.TRUE.equals(entity.getDeleted())) {
                deleted.add(entity);
            }
        }

        return deleted;
    }

    /**
     * Check if an indicator can be deleted
     */
    public Map<String, Object> checkDeletionPossibility(Long id) throws Exception {
        Map<String, Object> result = new HashMap<>();

        IndicCompteEntity entity = indicCompteRepository.findActiveById(id)
                .orElseThrow(() -> new Exception("Indicator not found with id " + id));

        result.put("id", id);
        result.put("code", entity.getIndicCompteCode());
        result.put("designation", entity.getIndicCompteDsg());
        result.put("type", entity.isMaster() ? "Master" : "Detail");

        List<String> blockingReasons = new ArrayList<>();
        boolean canDelete = true;

        // Check business rules
        if (entity.getIndicCompteBoolRegulateur() == 'O') {
            blockingReasons.add("Cannot delete regulator indicator");
            canDelete = false;
        }

        if (entity.getStatutIndicCompte() != null &&
                "ACTIF".equalsIgnoreCase(entity.getStatutIndicCompte().getStatutIndicCompteCode())) {
            blockingReasons.add("Cannot delete active indicator");
            canDelete = false;
        }

        if (entity.isMaster()) {
            long activeDetails = 0;
            if (entity.getDetailIndicators() != null) {
                activeDetails = entity.getDetailIndicators().stream()
                        .filter(detail -> Boolean.FALSE.equals(detail.getDeleted()))
                        .count();
            }

            if (activeDetails > 0) {
                blockingReasons.add("Master has " + activeDetails + " active detail indicators");
                canDelete = false;
            }
        }

        result.put("canDelete", canDelete);
        result.put("blockingReasons", blockingReasons);
        result.put("message", canDelete ?
                "Indicator can be deleted" :
                "Indicator cannot be deleted");

        return result;
    }

    // ========== PRIVATE VALIDATION METHODS ==========

    private void validateDeletionRules(IndicCompteEntity entity) throws Exception {
        // Rule 1: Don't delete regulator indicators
        if (entity.getIndicCompteBoolRegulateur() == 'O') { // OUI
            throw new MimException("CRUD", 4, "Cannot delete regulator indicator");
        }

        // Rule 2: Don't delete active indicators
        if (entity.getStatutIndicCompte() != null &&
                "ACTIF".equalsIgnoreCase(entity.getStatutIndicCompte().getStatutIndicCompteDsg())) {
            throw new MimException("CRUD", 7, "Cannot delete active indicator");
        }

        // Rule 3: Master with details check
        if (entity.isMaster() && entity.getDetailIndicators() != null) {
            long activeDetails = entity.getDetailIndicators().stream()
                    .filter(detail -> Boolean.FALSE.equals(detail.getDeleted()))
                    .count();

            if (activeDetails > 0) {
                throw new MimException("CRUD", 3,
                        "Cannot delete master indicator with active details");
            }
        }

        // Rule 4: Check other foreign key references (simplified check)
        // In practice, you might want to check each list individually
        if ((entity.getIndicCompteYs() != null && !entity.getIndicCompteYs().isEmpty()) ||
                (entity.getWalletDivIndicUtils() != null && !entity.getWalletDivIndicUtils().isEmpty()) ||
                (entity.getNiveauCompteIndicComptes() != null && !entity.getNiveauCompteIndicComptes().isEmpty()) ||
                (entity.getWalletDivIndicAutoEntities() != null && !entity.getWalletDivIndicAutoEntities().isEmpty())) {
            throw new MimException("CRUD", 3,
                    "Cannot delete indicator referenced by other entities");
        }
    }

    private void setAuditFields(IndicCompteEntity entity, String action) {
        // Set audit fields
        entity.setSysAction(action);
        entity.setSysDate(LocalDate.now());
        entity.setSysUser(getCurrentUser());
        entity.setSysAdresseIp(getClientIP());
    }

    private String getCurrentUser() {
        // TODO: Implement based on your authentication system
        // Example with Spring Security:
        // Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // return authentication != null ? authentication.getName() : "SYSTEM";
        return "SYSTEM";
    }

    private String getClientIP() {
        // TODO: Implement based on your request context
        // Example:
        // HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        // return request.getRemoteAddr();
        return "127.0.0.1";
    }
}