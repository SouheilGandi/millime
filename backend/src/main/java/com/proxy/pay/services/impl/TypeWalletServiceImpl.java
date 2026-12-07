package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.entities.IndicCompteEntity;
import com.proxy.pay.entities.StatutOperationEntity;
import com.proxy.pay.entities.StatutWalletEntity;
import com.proxy.pay.entities.TypeWalletEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.IndicCompteRepository;
import com.proxy.pay.repositories.StatutOperationRepository;
import com.proxy.pay.repositories.StatutWalletRepository;
import com.proxy.pay.repositories.TypeWalletRepository;
import com.proxy.pay.services.StatutOperationService;
import com.proxy.pay.services.StatutWalletService;
import com.proxy.pay.services.TypeWalletService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;

@Service
public class TypeWalletServiceImpl implements TypeWalletService , UniquenessService <TypeWalletEntity, TypeWalletRepository>{

    @Autowired
    private TypeWalletRepository typeWalletRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "typeWallet" ;
     

    @Override
    public TypeWalletEntity create(TypeWalletEntity e) throws Exception {
        // if (!typeWalletRepository.findByTypeWalletCode(entity.getTypeWalletCode()).isEmpty())
        //     throw new Exception("Code " +entity.getTypeWalletCode()+" dupliqué ");//+ entityName);
      


            validateUniqueFields(e, typeWalletRepository, Map.of(
                "typeWalletCode", "findByTypeWalletCode"
        
            ), entityName);
            
        return typeWalletRepository.save(e);
    }
    
    @Override
    public TypeWalletEntity update(Long id, TypeWalletEntity entity) throws Exception {
        // if (!typeWalletRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!typeWalletRepository.findById(id).get().getTypeWalletCode().equals(entity.getTypeWalletCode())) &&
        // 		!typeWalletRepository.findByTypeWalletCode(entity.getTypeWalletCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getTypeWalletCode()+" dupliqué "); //+ entityName);
        


        validateUniqueFieldsOnUpdate(id, entity, typeWalletRepository, Map.of(
            "typeWalletCode", "findByTypeWalletCode"
           
        ), entityName);
       
        entity.setTypeWalletId(id);
        return typeWalletRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!typeWalletRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
          try {
         validateEntityExists(id, typeWalletRepository,entityName);
        typeWalletRepository.deleteById(id);
        return true;
          } catch (DataIntegrityViolationException e) {
              // Catch constraint violation and throw MimException with CRUD 3
              throw new MimException("CRUD", 3);
          }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        typeWalletRepository.deleteTypeWalletByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public TypeWalletEntity getOne(Long id) throws Exception {
        if (!typeWalletRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return typeWalletRepository.findById(id).get();
    }


    @Override
    public List<TypeWalletEntity> getAll() {

        List<TypeWalletEntity> listTypeWallet = new ArrayList<TypeWalletEntity>();
        typeWalletRepository.findAll().forEach(listTypeWallet::add);
        return listTypeWallet;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<TypeWalletEntity> getAll(Pageable pageable) {
		Page<TypeWalletEntity> profPage = typeWalletRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}

 

 
 



  
}