package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.TypeComEntity;
import com.proxy.pay.entities.TypeReclamEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.TypeReclamModel;
import com.proxy.pay.repositories.TypeComRepository;
import com.proxy.pay.repositories.TypeReclamRepository;
import com.proxy.pay.services.TypeReclamService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class TypeReclamServiceImpl implements TypeReclamService , UniquenessService <TypeReclamEntity, TypeReclamRepository> {

    @Autowired
    private TypeReclamRepository typeReclamRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "typeReclam" ;
     

    @Override
    public TypeReclamEntity create(TypeReclamEntity e) throws Exception {
        // if (!typeReclamRepository.findByTypeReclamCode(entity.getTypeReclamCode()).isEmpty())
        //     throw new Exception("Code " +entity.getTypeReclamCode()+" dupliqué ");//+ entityName);
        
            validateUniqueFields(e, typeReclamRepository, Map.of(
                "typeReclamCode", "findByTypeReclamCode"
        
            ), entityName);
        return typeReclamRepository.save(e);
    }
    
    @Override
    public TypeReclamEntity update(Long id, TypeReclamEntity entity) throws Exception {
        // if (!typeReclamRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!typeReclamRepository.findById(id).get().getTypeReclamCode().equals(entity.getTypeReclamCode())) &&
        // 		!typeReclamRepository.findByTypeReclamCode(entity.getTypeReclamCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getTypeReclamCode()+" dupliqué "); //+ entityName);
        
    

            validateUniqueFieldsOnUpdate(id, entity, typeReclamRepository, Map.of(
                "typeReclamCode", "findByTypeReclamCode"
               
            ), entityName);
        entity.setTypeReclamId(id);
        return typeReclamRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!typeReclamRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
           try {
            validateEntityExists(id, typeReclamRepository,entityName); 
            typeReclamRepository.deleteById(id);
        return true;
           } catch (DataIntegrityViolationException e) {
               // Catch constraint violation and throw MimException with CRUD 3
               throw new MimException("CRUD", 3);
           }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        typeReclamRepository.deleteTypeReclamByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public TypeReclamEntity getOne(Long id) throws Exception {
        if (!typeReclamRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return typeReclamRepository.findById(id).get();
    }


    @Override
    public List<TypeReclamEntity> getAll() {

        List<TypeReclamEntity> listTypeReclam = new ArrayList<TypeReclamEntity>();
        typeReclamRepository.findAll().forEach(listTypeReclam::add);
        return listTypeReclam;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<TypeReclamEntity> getAll(Pageable pageable) {
		Page<TypeReclamEntity> profPage = typeReclamRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




    @Override
    public TypeReclamModel createFromModel(TypeReclamModel typeReclamModel) throws Exception {
        if (!typeReclamRepository.findByTypeReclamCode(typeReclamModel.getTypeReclamCode()).isEmpty())
            throw new Exception("Code " +typeReclamModel.getTypeReclamCode()+" dupliqué ");//+ entityName);
//use here map struct            
            TypeReclamEntity entity = TypeReclamEntity.builder()
                                                      .typeReclamCode(typeReclamModel.getTypeReclamCode())
                                                      .typeReclamDsg(typeReclamModel.getTypeReclamDsg())
                                                      .build();
      
            entity=typeReclamRepository.save(entity);

            return typeReclamModel  .builder()
                                    .typeReclamCode (entity.getTypeReclamCode())
                                    .typeReclamDsg  (entity.getTypeReclamDsg())
                                    .build();
                        }

  
}