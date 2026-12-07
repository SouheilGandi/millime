package com.proxy.pay.services.impl;

import java.util.*;


import com.proxy.pay.entities.CritereEntity;
import com.proxy.pay.entities.FacturierEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.CritereRepository;
import com.proxy.pay.repositories.FacturierRepository;
import com.proxy.pay.services.CritereService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class CritereServiceImpl implements CritereService , UniquenessService <CritereEntity, CritereRepository>  {

    @Autowired
    private CritereRepository critereRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "critere" ;
     

    @Override
    public CritereEntity create(CritereEntity e) throws Exception {
        // if (!critereRepository.findByCritereCode(entity.getCritereCode()).isEmpty())
        //     throw new Exception("Code " +entity.getCritereCode()+" dupliqué ");//+ entityName);
      
       
            validateUniqueFields(e, critereRepository, Map.of(
                "critereCode", "findByCritereCode"
        
            ), entityName);
    
       
            return critereRepository.save(e);
    }
    
    @Override
    public CritereEntity update(Long id, CritereEntity entity) throws Exception {
        // if (!critereRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!critereRepository.findById(id).get().getCritereCode().equals(entity.getCritereCode())) &&
        // 		!critereRepository.findByCritereCode(entity.getCritereCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getCritereCode()+" dupliqué "); //+ entityName);
        

            validateUniqueFieldsOnUpdate(id, entity, critereRepository, Map.of(
                "critereCode", "findByCritereCode"
        
               
            ), entityName);
    
        entity.setCritereId(id);
        return critereRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!critereRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
            validateEntityExists(id, critereRepository,entityName); 
            critereRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        critereRepository.deleteCritereByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public CritereEntity getOne(Long id) throws Exception {
        if (!critereRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return critereRepository.findById(id).get();
    }


    @Override
    public List<CritereEntity> getAll() {

        List<CritereEntity> listCritere = new ArrayList<CritereEntity>();
        critereRepository.findAll().forEach(listCritere::add);
        return listCritere;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<CritereEntity> getAll(Pageable pageable) {
		Page<CritereEntity> profPage = critereRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}