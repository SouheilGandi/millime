package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.CategorieAgentPaiEntity;
import com.proxy.pay.entities.DelegationOperationEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.CategorieAgentPaiRepository;
import com.proxy.pay.repositories.DelegationOperationRepository;
import com.proxy.pay.repositories.NiveauCompteRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.services.DelegationOperationService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.SQLException;




@Service
public class DelegationOperationServiceImpl implements DelegationOperationService, UniquenessService <DelegationOperationEntity, DelegationOperationRepository> {

    @Autowired
    private DelegationOperationRepository delegationOperationRepository;

    @Autowired
    private    CategorieAgentPaiRepository  categorieAgentPaiRepository;

    @Autowired
    private OperationRepository operationRepository;


    @Autowired
    private NiveauCompteRepository niveauCompteRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "delegationOperation" ;
     

    @Override
    public DelegationOperationEntity create(DelegationOperationEntity entity) throws Exception {
        // if (!delegationOperationRepository.findByDelegationOperationCode(entity.getDelegationOperationCode()).isEmpty())
        //     throw new Exception("Code " +entity.getdelegation  getDelegationOperationCode()+" dupliqué ");//+ entityName);
      
 
    
        return delegationOperationRepository.save(entity);
    }
    
    @Override
    public DelegationOperationEntity update(Long id, DelegationOperationEntity entity) throws Exception {
        if (!delegationOperationRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!delegationOperationRepository.findById(id).get().getDelegationOperationCode().equals(entity.getDelegationOperationCode())) &&
        // 		!delegationOperationRepository.findByDelegationOperationCode(entity.getDelegationOperationCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getDelegationOperationCode()+" dupliqué "); //+ entityName);
        
    
        entity.setDelegationOperationId(id);
        return delegationOperationRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!delegationOperationRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            delegationOperationRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        delegationOperationRepository.deleteDelegationOperationByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public DelegationOperationEntity getOne(Long id) throws Exception {
        if (!delegationOperationRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return delegationOperationRepository.findById(id).get();
    }


    @Override
    public List<DelegationOperationEntity> getAll() {

        List<DelegationOperationEntity> listDelegationOperation = new ArrayList<DelegationOperationEntity>();
        delegationOperationRepository.findAll().forEach(listDelegationOperation::add);
        return listDelegationOperation;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<DelegationOperationEntity> getAll(Pageable pageable) {
		Page<DelegationOperationEntity> profPage = delegationOperationRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}



   @Transactional( rollbackFor  = SQLException.class)
   @Override
   public  DelegationOperationEntity addFereignKDelegationOperation (
    Long categorieAgentPaiId,
    Long operationId,
    Long niveauCompteId,
    Long delegationOperationId)  throws Exception {

        CategorieAgentPaiEntity cAgentPais=null;
        TypeOpEntity op=null;
        DelegationOperationEntity delegationOperation=null;
        NiveauCompteEntity niveauCompte= null;
           
        try{
            if (!categorieAgentPaiRepository.findById(categorieAgentPaiId).isPresent())
              throw new Exception("Unable to find  categorieAgentPai with id " + categorieAgentPaiId);
          
           
            if (!operationRepository.findById(operationId).isPresent())
                  throw new Exception("Unable to find operation with id " + operationId);
    

                  if (!niveauCompteRepository.findById(niveauCompteId).isPresent())
                  throw new Exception("Unable to find niveauCompte with id " + niveauCompteId);
    

                  
          
            delegationOperation = delegationOperationRepository.getById(delegationOperationId);

            cAgentPais= categorieAgentPaiRepository.getById(categorieAgentPaiId);
            op=operationRepository.getById(operationId);
            niveauCompte=niveauCompteRepository.getById(niveauCompteId);
           
            
            delegationOperation.setCategorieAgentPai(cAgentPais);
            delegationOperation.setTypeOperation(op);
            delegationOperation.setNiveauCompte(niveauCompte);



  
      }
      catch(Exception sqlException){
         System.out.println(sqlException.getMessage());
      }
  
          return delegationOperation;
  
    }




  
}
