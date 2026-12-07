package com.proxy.pay.services.impl;


import java.util.*;

import com.proxy.pay.entities.DocInEntity;
import com.proxy.pay.entities.FormeJuridiqueEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.repositories.FormeJuridiqueRepository;
import com.proxy.pay.services.DocInService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class DocInServiceImpl implements DocInService , UniquenessService <DocInEntity, DocInRepository> {

    @Autowired
    private DocInRepository docInRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "docIn" ;
     

    @Override
    public DocInEntity create(DocInEntity e) throws Exception {
        // if (!docInRepository.findByDocInCode(entity.getDocInCode()).isEmpty())
        //     throw new Exception("Code " +entity.getDocInCode()+" dupliqué ");//+ entityName);
      

        validateUniqueFields(e, docInRepository, Map.of(
            "docInCode", "findByDocInCode"
    
        ), entityName);
        return docInRepository.save(e);
    }
    
    @Override
    public DocInEntity update(Long id, DocInEntity entity) throws Exception {
        // if (!docInRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!docInRepository.findById(id).get().getDocInCode().equals(entity.getDocInCode())) &&
        // 		!docInRepository.findByDocInCode(entity.getDocInCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getDocInCode()+" dupliqué "); //+ entityName);
        
       

        validateUniqueFieldsOnUpdate(id, entity, docInRepository, Map.of(
            "docInCode", "findByDocInCode"
           
        ), entityName);
        entity.setDocInId(id);
        return docInRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!docInRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
          try {
             validateEntityExists(id, docInRepository,entityName);
            docInRepository.deleteById(id);
        return true;
          } catch (DataIntegrityViolationException e) {
              // Catch constraint violation and throw MimException with CRUD 3
              throw new MimException("CRUD", 3);
          }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        docInRepository.deleteDocInByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public DocInEntity getOne(Long id) throws Exception {
        if (!docInRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return docInRepository.findById(id).get();
    }


    @Override
    public List<DocInEntity> getAll() {

        List<DocInEntity> listDocIn = new ArrayList<DocInEntity>();
        docInRepository.findAll().forEach(listDocIn::add);
        return listDocIn;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<DocInEntity> getAll(Pageable pageable) {
		Page<DocInEntity> profPage = docInRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}