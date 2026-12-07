package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.ReclamEntity;
import com.proxy.pay.entities.ReclamHistEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.ReclamHistRepository;
import com.proxy.pay.repositories.ReclamRepository;
import com.proxy.pay.services.ReclamHistService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class ReclamHistServiceImpl implements ReclamHistService {

    @Autowired
    private ReclamHistRepository reclamHistRepository;
    @Autowired
    private ReclamRepository reclamRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "reclamHist" ;
     


     @Override
     public ReclamHistEntity create(ReclamHistEntity reclamHist) throws Exception {

         return reclamHistRepository.save(reclamHist);
     }
     
    
    @Override
    public ReclamHistEntity update(Long id, ReclamHistEntity entity) throws Exception {
        if (!reclamHistRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        
    
        entity.setReclamHistId(id);
        return reclamHistRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
         try {
        if (!reclamHistRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            reclamHistRepository.deleteById(id);
        return true;
         } catch (DataIntegrityViolationException e) {
             // Catch constraint violation and throw MimException with CRUD 3
             throw new MimException("CRUD", 3);
         }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        reclamHistRepository.deleteReclamHistByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public ReclamHistEntity getOne(Long id) throws Exception {
        if (!reclamHistRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return reclamHistRepository.findById(id).get();
    }


    @Override
    public List<ReclamHistEntity> getAll() {

        List<ReclamHistEntity> listReclamHist = new ArrayList<ReclamHistEntity>();
        reclamHistRepository.findAll().forEach(listReclamHist::add);
        return listReclamHist;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<ReclamHistEntity> getAll(Pageable pageable) {
		Page<ReclamHistEntity> profPage = reclamHistRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}