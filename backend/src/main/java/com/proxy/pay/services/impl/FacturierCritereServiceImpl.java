package com.proxy.pay.services.impl;

import java.util.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.CritereEntity;
import com.proxy.pay.entities.FacturierCritereEntity;
import com.proxy.pay.entities.FacturierEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.CritereRepository;
import com.proxy.pay.repositories.FacturierCritereRepository;
import com.proxy.pay.repositories.FacturierRepository;
import com.proxy.pay.services.FacturierCritereService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class FacturierCritereServiceImpl implements FacturierCritereService {

    @Autowired
    private FacturierCritereRepository facturierCritereRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "facturierCritere" ;
     

    @Autowired
    CritereRepository critereRepository;
    
    @Autowired
    FacturierRepository facturierRepository;
    
    @PersistenceContext
    private EntityManager entityManager;


    private CritereEntity resolveCritere(CritereEntity critere) throws MimException {
        if (critere != null && critere.getCritereId() != null) {
            Optional<CritereEntity> optionalCritere = critereRepository.findById(critere.getCritereId());
            return optionalCritere.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }
 
    private FacturierEntity resolveFacturier(FacturierEntity facturier) throws MimException {
        if (facturier != null && facturier.getFacturierId() != null) {
            Optional<FacturierEntity> optionalFacturier = facturierRepository.findById(facturier.getFacturierId());
            return optionalFacturier.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }


    @Transactional
    @Override
    public FacturierCritereEntity create(FacturierCritereEntity facturierCritere) throws Exception {
        if (facturierCritere == null) {
             throw new  MimException ("valeur facturier critère nulle");
        }
        CritereEntity critere = resolveCritere(facturierCritere.getCritere());
        FacturierEntity facturier = resolveFacturier(facturierCritere.getFacturier());
        FacturierCritereEntity managedOpp;

        facturierCritere.setCritere(critere);
        facturierCritere.setFacturier(facturier);

        managedOpp = entityManager.merge(facturierCritere);
        return managedOpp;
     
    }
        
    @Override
    public FacturierCritereEntity update(Long id, FacturierCritereEntity entity) throws Exception {
        if (!facturierCritereRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);     
    
        entity.setFacturierCritereId(id);
        return facturierCritereRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!facturierCritereRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            facturierCritereRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        facturierCritereRepository.deleteFacturierCritereByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public FacturierCritereEntity getOne(Long id) throws Exception {
        if (!facturierCritereRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return facturierCritereRepository.findById(id).get();
    }


    @Override
    public List<FacturierCritereEntity> getAll() {

        List<FacturierCritereEntity> listFacturierCritere = new ArrayList<FacturierCritereEntity>();
        facturierCritereRepository.findAll().forEach(listFacturierCritere::add);
        return listFacturierCritere;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<FacturierCritereEntity> getAll(Pageable pageable) {
		Page<FacturierCritereEntity> profPage = facturierCritereRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}