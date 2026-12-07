package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.entities.StatutDemandeEntity;
import com.proxy.pay.entities.StatutOperationEntity;
import com.proxy.pay.entities.StatutWalletEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.repositories.StatutOperationRepository;
import com.proxy.pay.repositories.StatutWalletRepository;
import com.proxy.pay.services.StatutOperationService;
import com.proxy.pay.services.StatutWalletService;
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
public class StatutWalletServiceImpl implements StatutWalletService , UniquenessService <StatutWalletEntity, StatutWalletRepository> {

    @Autowired
    private StatutWalletRepository statutWalletRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "StatutWallet" ;
     

    @Override
    public StatutWalletEntity create(StatutWalletEntity e) throws Exception {
        // if (!statutWalletRepository.findByStatutWalletCode(entity.getStatutWalletCode()).isEmpty())
        //     throw new Exception("Code " +entity.getStatutWalletCode()+" dupliqué ");//+ entityName);
      
            validateUniqueFields(e, statutWalletRepository, Map.of(
                "statutWalletCode", "findByStatutWalletCode"
        
            ), entityName);



        return statutWalletRepository.save(e);
    }
    
    @Override
    public StatutWalletEntity update(Long id, StatutWalletEntity entity) throws Exception {
        // if (!statutWalletRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!statutWalletRepository.findById(id).get().getStatutWalletCode().equals(entity.getStatutWalletCode())) &&
        // 		!statutWalletRepository.findByStatutWalletCode(entity.getStatutWalletCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getStatutWalletCode()+" dupliqué "); //+ entityName);
        
       
            validateUniqueFieldsOnUpdate(id, entity, statutWalletRepository, Map.of(
                "statutWalletCode", "findByStatutWalletCode"
               
            ), entityName);
       

        entity.setStatutWalletId(id);
        return statutWalletRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!statutWalletRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        try {
            validateEntityExists(id, statutWalletRepository,entityName);  
            statutWalletRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        statutWalletRepository.deleteStatutWalletByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public StatutWalletEntity getOne(Long id) throws Exception {
        if (!statutWalletRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return statutWalletRepository.findById(id).get();
    }


    @Override
    public List<StatutWalletEntity> getAll() {

        List<StatutWalletEntity> listStatutWallet = new ArrayList<StatutWalletEntity>();
        statutWalletRepository.findAll().forEach(listStatutWallet::add);
        return listStatutWallet;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<StatutWalletEntity> getAll(Pageable pageable) {
		Page<StatutWalletEntity> profPage = statutWalletRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}

 

 
 



  
}