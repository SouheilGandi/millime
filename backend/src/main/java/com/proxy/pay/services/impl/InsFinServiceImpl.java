package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;


import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.TypeInsFinEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.TypeInsFinRepository;
import com.proxy.pay.services.InsFinService;
import com.proxy.pay.services.TypeInsFinService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class InsFinServiceImpl implements InsFinService , UniquenessService <InsFinEntity, InsFinRepository> {

    @Autowired
    private InsFinRepository insFinRepository;

    @Autowired
    private TypeInsFinRepository typeInsFinRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "insFin" ;
     

    @Override
    public InsFinEntity create(InsFinEntity e) throws Exception {
    
            validateUniqueFields(e, insFinRepository, Map.of(
                "insFinCode", "findByInsFinCode",
                "insFinCodeAlpha", "findByInsFinCodeAlpha"
               // "insFinBoolMillimePayTrue","findByInsFinBoolMillimePayTrue"            
            ), entityName);

        InsFinEntity instExploitant = insFinRepository.findFirstByInsFinBoolMillimePayTrue();
        if ( e.isInsFinBoolMillimePay() && instExploitant != null)
            throw new MimException("CRUD", 0,"un seul institut de paiement est autorisé");

        return insFinRepository.save(e);
    }
    
    @Override
    public InsFinEntity update(Long id, InsFinEntity entity) throws Exception {
            validateUniqueFieldsOnUpdate(id, entity, insFinRepository, Map.of(
                "insFinCode", "findByInsFinCode",
                "insFinCodeAlpha", "findByInsFinCodeAlpha"               
            ), entityName);
    
        entity.setInsFinId(id);
        return insFinRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
            validateEntityExists(id, insFinRepository, entityName);
            insFinRepository.deleteById(id);
            return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }


    @Transactional( rollbackFor  = SQLException.class)
    @Override
    public InsFinEntity addFereignType( Long typeFinId,Long insFinId)  throws Exception {

        TypeInsFinEntity typeInsFin = null ;
        InsFinEntity pp = null ;
           
        try{
          if (!typeInsFinRepository.findById(typeFinId).isPresent())
        	throw new Exception("Unable to find  Type Ins. Fin. with id " + typeFinId);
        
        if (!insFinRepository.findById(insFinId).isPresent())
            throw new Exception("Unable to find Ins. Fin. with id " + insFinId);

       

         typeInsFin = typeInsFinRepository.getById(typeFinId);
        
         pp = insFinRepository.getById(insFinId);
        
        pp.setTypeInsFin(typeInsFin);
       

        //ppRepository.save(pp);
    }
    catch(SQLException sqlException){
  //      System.out.println(sqlException.getMessage());
    }

        return pp;

    }



    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        insFinRepository.deleteInsFinByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public InsFinEntity getOne(Long id) throws Exception {
        if (!insFinRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return insFinRepository.findById(id).get();
    }


    @Override
    public List<InsFinEntity> getAll() {

        List<InsFinEntity> listActivite = new ArrayList<InsFinEntity>();
        insFinRepository.findAll().forEach(listActivite::add);
        return listActivite;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<InsFinEntity> getAll(Pageable pageable) {
		Page<InsFinEntity> profPage = insFinRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}