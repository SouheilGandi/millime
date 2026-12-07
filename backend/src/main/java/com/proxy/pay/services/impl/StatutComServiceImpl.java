package com.proxy.pay.services.impl;

import java.util.*;


import com.proxy.pay.entities.StatutComEntity;
import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.StatutComRepository;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.services.StatutComService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class StatutComServiceImpl implements StatutComService  , UniquenessService <StatutComEntity, StatutComRepository>{

    @Autowired
    private StatutComRepository statutComRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "statutCom" ;
     

    @Override
    public StatutComEntity create(StatutComEntity e) throws Exception {
        // if (!statutComRepository.findByStatutComCode(entity.getStatutComCode()).isEmpty())
        //     throw new Exception("Code " +entity.getStatutComCode()+" dupliqué ");//+ entityName);
      

        validateUniqueFields(e, statutComRepository, Map.of(
            "statutComCode", "findByStatutComCode"
    
        ), entityName);


        return statutComRepository.save(e);
    }

    
    
    @Override
    public StatutComEntity update(Long id, StatutComEntity entity) throws Exception {
        // if (!statutComRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!statutComRepository.findById(id).get().getStatutComCode().equals(entity.getStatutComCode())) &&
        // 		!statutComRepository.findByStatutComCode(entity.getStatutComCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getStatutComCode()+" dupliqué "); //+ entityName);
        
            validateUniqueFieldsOnUpdate(id, entity, statutComRepository, Map.of(
                "statutComCode", "findByStatutComCode"
               
            ), entityName);
    
        entity.setStatutComId(id);
        return statutComRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!statutComRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
            validateEntityExists(id, statutComRepository,entityName);  
            statutComRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        statutComRepository.deleteStatutComByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public StatutComEntity getOne(Long id) throws Exception {
        if (!statutComRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return statutComRepository.findById(id).get();
    }


    @Override
    public List<StatutComEntity> getAll() {

        List<StatutComEntity> listStatutCom = new ArrayList<StatutComEntity>();
        statutComRepository.findAll().forEach(listStatutCom::add);
        return listStatutCom;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<StatutComEntity> getAll(Pageable pageable) {
		Page<StatutComEntity> profPage = statutComRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}