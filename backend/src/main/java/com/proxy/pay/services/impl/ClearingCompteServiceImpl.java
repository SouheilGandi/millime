package com.proxy.pay.services.impl;

import java.math.BigDecimal;
import java.util.*;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.ClearingCompteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.ClearingCompteRepository;
import com.proxy.pay.services.ClearingCompteService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ClearingCompteServiceImpl implements ClearingCompteService {

    @Autowired
    private ClearingCompteRepository clearingCompteRepository;
    private String entityName = "clearingCompte";

    @Override
    public ClearingCompteEntity create(ClearingCompteEntity e) throws Exception {

        if (!clearingCompteRepository.findByClearingCompteNo(e.getClearingCompteNo()).isEmpty())
            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, e.getClearingCompteNo());

        return clearingCompteRepository.save(e);
    }

    @Override
    public ClearingCompteEntity update(Long id, ClearingCompteEntity e) throws Exception {
        if (!clearingCompteRepository.findById(id).isPresent()) {

            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE,
                    entityName,
                    id.toString());
        }

        if ((!clearingCompteRepository.findById(id).get().getClearingCompteNo().equals(e.getClearingCompteNo())) &&
                !clearingCompteRepository.findByClearingCompteNo(e.getClearingCompteNo()).isEmpty())

            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, e.getClearingCompteNo());

        e.setClearingCompteId(id);
        return clearingCompteRepository.save(e);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!clearingCompteRepository.findById(id).isPresent())

            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, entityName,
                    id.toString());

        clearingCompteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        clearingCompteRepository.deleteClearingCompteByIds(Arrays.asList(ids));
        return true;
    }

    @Override
    public ClearingCompteEntity getOne(Long id) throws Exception {
        if (!clearingCompteRepository.findById(id).isPresent())
            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE,
                    entityName,
                    id.toString());
        return clearingCompteRepository.findById(id).get();
    }

    @Override
    public List<ClearingCompteEntity> getAll() {

        List<ClearingCompteEntity> listClearingCompte = new ArrayList<ClearingCompteEntity>();
        clearingCompteRepository.findAll().forEach(listClearingCompte::add);
        return listClearingCompte;
    }

    @Override
    public Page<ClearingCompteEntity> getAll(Pageable pageable) {
        Page<ClearingCompteEntity> profPage = clearingCompteRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    public void updateClearingCompte(String clearingNo,
            String direction,
            BigDecimal montant,
            boolean isAffectation) throws MimException {

        if (clearingNo == null || montant == null || direction == null) {
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
        }

        direction = direction.trim().toUpperCase();
        if (!"IN".equals(direction) && !"OUT".equals(direction)) {
            throw new MimException("BUSINESS", "ClearingCompte direction must be IN or OUT");
        }

        ClearingCompteEntity compte = clearingCompteRepository
                .findByClearingCompteNoAndClearingCompteBoolInOut(clearingNo, direction);

        if (compte == null) {
            throw new MimException("BUSINESS", "ClearingCompte not found for no=" + clearingNo + " dir=" + direction);
        }

        if (isAffectation) {
            BigDecimal current = Optional.ofNullable(compte.getClearingCompteMontantAffecte()).orElse(BigDecimal.ZERO);
            compte.setClearingCompteMontantAffecte(current.add(montant));
        } else {
            BigDecimal current = Optional.ofNullable(compte.getClearingCompteMontantApure()).orElse(BigDecimal.ZERO);
            BigDecimal affecte = Optional.ofNullable(compte.getClearingCompteMontantAffecte()).orElse(BigDecimal.ZERO);

            BigDecimal newValue = current.add(montant);
            if (newValue.compareTo(affecte) != 0) {
                log.info("affecte-apure=" + newValue.subtract(affecte).toString());
                // throw new MimException("BUSINESS",
                // ExceptionConstantes.BUSINESS.CLEARING_COMPTE_EXCEEDS_AFFECTE);
            }

            compte.setClearingCompteMontantApure(newValue);
        }

        clearingCompteRepository.save(compte); // persist
    }

    public BigDecimal getClearingCompteSolde(String clearingNo,
            String direction,
            boolean isAffectation) throws MimException {
        if (clearingNo == null || direction == null) {
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
        }

        direction = direction.trim().toUpperCase();
        if (!"IN".equals(direction) && !"OUT".equals(direction)) {
            throw new MimException("BUSINESS", "ClearingCompte direction must be IN or OUT");
        }

        ClearingCompteEntity compte = clearingCompteRepository
                .findByClearingCompteNoAndClearingCompteBoolInOut(clearingNo, direction);

        if (compte == null) {
            throw new MimException("BUSINESS", "ClearingCompte not found for no=" + clearingNo + " dir=" + direction);
        }

        return isAffectation
                ? Optional.ofNullable(compte.getClearingCompteMontantAffecte()).orElse(BigDecimal.ZERO)
                : Optional.ofNullable(compte.getClearingCompteMontantApure()).orElse(BigDecimal.ZERO);
    }

    // @Override
    // public void updateClearingCompte(String clrCompteNo,
    // BigDecimal montant
    // ) throws MimException {
    // ClearingCompteEntity clearing =
    // clearingCompteRepository.findFirstByClearingCompteNo(clrCompteNo).orElseThrow(()
    // ->{
    // log.info("ClearingCompte non trouvé");
    // return new MimException("BUSINESS",
    // ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE);
    // });
    // updateClearingCompte(clearing, montant, true);

    // }

    // public void updateClearingCompte2(ClearingCompteEntity clrCompte,
    // BigDecimal montant,
    // boolean isAffectation) throws MimException {
    // if (clrCompte == null || montant == null) {
    // log.warn("ClearingCompte or montant is null");
    // throw new MimException("BUSINESS",
    // ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
    // }

    // if ("IN".equalsIgnoreCase(clrCompte.getClearingCompteBoolInOut())) {
    // // In: we add value to affecté (like créditing)
    // BigDecimal current =
    // Optional.ofNullable(clrCompte.getClearingCompteMontantAffecte()).orElse(BigDecimal.ZERO);
    // BigDecimal newValue = current.add(montant);
    // clrCompte.setClearingCompteMontantAffecte(newValue);
    // } else if ("OUT".equalsIgnoreCase(clrCompte.getClearingCompteBoolInOut())) {
    // // Out: we consume value from apuré (like débiting)
    // BigDecimal current =
    // Optional.ofNullable(clrCompte.getClearingCompteMontantApure()).orElse(BigDecimal.ZERO);
    // BigDecimal newValue = current.add(montant);

    // // Optional limit check
    // if (newValue.compareTo(clrCompte.getClearingCompteMontantAffecte()) > 0) {
    // throw new MimException("BUSINESS",
    // ExceptionConstantes.BUSINESS.CLEARING_COMPTE_EXCEEDS_AFFECTE);
    // }

    // clrCompte.setClearingCompteMontantApure(newValue);
    // } else {
    // throw new MimException("BUSINESS", "ClearingCompte direction IN/OUT
    // unknown");
    // }

    // // Optionally persist here if not managed elsewhere
    // // clearingCompteRepository.save(compte);
    // }

    // @Override
    // public void updateClearingCompte(ClearingCompteEntity compte,
    // BigDecimal montant,
    // boolean isAffectation) throws MimException {
    // if (compte == null || montant == null) {
    // throw new MimException("BUSINESS",
    // ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
    // }
    // if (isAffectation) {
    // // During transaction execution
    // BigDecimal current =
    // Optional.ofNullable(compte.getClearingCompteMontantAffecte()).orElse(BigDecimal.ZERO);
    // compte.setClearingCompteMontantAffecte(current.add(montant));
    // } else {
    // // During institutional clearing
    // BigDecimal current =
    // Optional.ofNullable(compte.getClearingCompteMontantApure()).orElse(BigDecimal.ZERO);
    // BigDecimal affecte =
    // Optional.ofNullable(compte.getClearingCompteMontantAffecte()).orElse(BigDecimal.ZERO);
    // BigDecimal newValue = current.add(montant);
    // if (newValue.compareTo(affecte) > 0) {
    // throw new MimException("BUSINESS",
    // ExceptionConstantes.BUSINESS.CLEARING_COMPTE_EXCEEDS_AFFECTE);
    // }
    // compte.setClearingCompteMontantApure(newValue);
    // }
    // }

}