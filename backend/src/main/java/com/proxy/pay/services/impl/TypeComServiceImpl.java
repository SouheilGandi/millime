package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.StatutCaisseEntity;
import com.proxy.pay.entities.TypeComEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.StatutCaisseRepository;
import com.proxy.pay.repositories.TypeComRepository;
import com.proxy.pay.services.TypeComService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class TypeComServiceImpl implements TypeComService , UniquenessService <TypeComEntity, TypeComRepository> {

    @Autowired
    private TypeComRepository typeComRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "typeCom" ;
     

    @Override
    public TypeComEntity create(TypeComEntity e) throws Exception {
        // if (!typeComRepository.findByTypeComCode(entity.getTypeComCode()).isEmpty())
        //     throw new Exception("Code " +entity.getTypeComCode()+" dupliqué ");//+ entityName);
      
       
            validateUniqueFields(e, typeComRepository, Map.of(
                "typeComCode", "findByTypeComCode"
        
            ), entityName);
       
            return typeComRepository.save(e);
    }
    
    @Override
    public TypeComEntity update(Long id, TypeComEntity entity) throws Exception {
        // if (!typeComRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!typeComRepository.findById(id).get().getTypeComCode().equals(entity.getTypeComCode())) &&
        // 		!typeComRepository.findByTypeComCode(entity.getTypeComCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getTypeComCode()+" dupliqué "); //+ entityName);
        

            validateUniqueFieldsOnUpdate(id, entity, typeComRepository, Map.of(
                "typeComCode", "findByTypeComCode"
               
            ), entityName);
    
        entity.setTypeComId(id);
        return typeComRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!typeComRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
          try {
            validateEntityExists(id, typeComRepository,entityName);  
            typeComRepository.deleteById(id);
        return true;
          } catch (DataIntegrityViolationException e) {
              // Catch constraint violation and throw MimException with CRUD 3
              throw new MimException("CRUD", 3, entityName);
          }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        typeComRepository.deleteTypeComByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public TypeComEntity getOne(Long id) throws Exception {
        if (!typeComRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return typeComRepository.findById(id).get();
    }


    @Override
    public List<TypeComEntity> getAll() {

        List<TypeComEntity> listTypeCom = new ArrayList<TypeComEntity>();
        typeComRepository.findAll().forEach(listTypeCom::add);
        return listTypeCom;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<TypeComEntity> getAll(Pageable pageable) {
		Page<TypeComEntity> profPage = typeComRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}