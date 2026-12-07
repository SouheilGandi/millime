package com.proxy.pay.services.impl;

import java.util.*;


import com.proxy.pay.entities.DemOuvCompteMandDocEntity;


import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.DemOuvCompteMandDocRepository;
import com.proxy.pay.services.DemOuvCompteMandDocService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class DemOuvCompteMandDocServiceImpl implements DemOuvCompteMandDocService {

    @Autowired
    private DemOuvCompteMandDocRepository demOuvCompteMandDocRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "demOuvCompteMandDoc" ;
     

    @Override
    public DemOuvCompteMandDocEntity create(DemOuvCompteMandDocEntity entity) throws Exception {
       
        
        return demOuvCompteMandDocRepository.save(entity);
    }
    
    @Override
    public DemOuvCompteMandDocEntity update(Long id, DemOuvCompteMandDocEntity entity) throws Exception {
        
        if (!demOuvCompteMandDocRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);


        DemOuvCompteMandDocEntity dema = demOuvCompteMandDocRepository.findById(id).get();
      
        
        //entity.setDemandeOuvCompteTmp(dema.getDemandeOuvCompteTmp());

        entity.setDemNewCompte(dema.getDemNewCompte());
        entity.setDemOuvCompteMandDocId(id);
        return demOuvCompteMandDocRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!demOuvCompteMandDocRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            demOuvCompteMandDocRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

  
    

    @Override
    public DemOuvCompteMandDocEntity getOne(Long id) throws Exception {
        if (!demOuvCompteMandDocRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return demOuvCompteMandDocRepository.findById(id).get();
    }


    @Override
    public List<DemOuvCompteMandDocEntity> getAll() {

        List<DemOuvCompteMandDocEntity> listDemOuvCompteMandDoc = new ArrayList<DemOuvCompteMandDocEntity>();
        demOuvCompteMandDocRepository.findAll().forEach(listDemOuvCompteMandDoc::add);
        return listDemOuvCompteMandDoc;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<DemOuvCompteMandDocEntity> getAll(Pageable pageable) {
		Page<DemOuvCompteMandDocEntity> profPage = demOuvCompteMandDocRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}