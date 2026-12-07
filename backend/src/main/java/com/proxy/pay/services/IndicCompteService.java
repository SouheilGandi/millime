package com.proxy.pay.services;



import com.proxy.pay.entities.IndicCompteEntity;
import com.proxy.pay.models.IndicCompteModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;


public interface IndicCompteService extends BaseService<IndicCompteEntity, IndicCompteModel,Long> {

    // Existing methods
    IndicCompteEntity create(IndicCompteEntity e) throws Exception;
    IndicCompteEntity update(Long id, IndicCompteEntity entity) throws Exception;
    boolean delete(Long id) throws Exception;
    boolean deleteIDS(Long[] ids) throws Exception;
    IndicCompteEntity getOne(Long id) throws Exception;
    List<IndicCompteEntity> getAll();
    Page<IndicCompteEntity> getAll(Pageable pageable);

    // NEW METHODS for master-detail functionality
    List<IndicCompteEntity> getMasterIndicators();
    List<IndicCompteEntity> getDetailIndicators(Long masterId) throws Exception;
    IndicCompteEntity createDetailIndicator(IndicCompteEntity detail, Long masterId) throws Exception;
    List<IndicCompteEntity> findByIndicCompteBoolMaitreDetail(Character type);

    // Additional methods for logical deletion
    boolean restoreIndicator(Long id) throws Exception;
    List<IndicCompteEntity> getDeletedIndicators();
    Map<String, Object> checkDeletionPossibility(Long id) throws Exception;
}
