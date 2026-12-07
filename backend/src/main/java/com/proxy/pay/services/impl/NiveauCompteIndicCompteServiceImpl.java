package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.exception.MimException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.SQLException;

import com.proxy.pay.entities.IndicCompteEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.NiveauCompteIndicCompteEntity;
import com.proxy.pay.repositories.IndicCompteRepository;
import com.proxy.pay.repositories.NiveauCompteIndicCompteRepository;
import com.proxy.pay.repositories.NiveauCompteRepository;
import com.proxy.pay.services.NiveauCompteIndicCompteService;

@Service
public class NiveauCompteIndicCompteServiceImpl implements NiveauCompteIndicCompteService {

    @Autowired
    private NiveauCompteIndicCompteRepository niveauCompteIndicCompteRepository;

    @Autowired
    private NiveauCompteRepository  niveauCompteRepository;

    @Autowired
    private IndicCompteRepository indicCompteRepository;



    // @Value("${entity.name.partenaire}")
     private  String entityName = "niveauCompteIndicCompteRepository" ;
     

    @Override
    public NiveauCompteIndicCompteEntity create(NiveauCompteIndicCompteEntity entity) throws Exception {
        
        return niveauCompteIndicCompteRepository.save(entity);
    }
    
    @Override
    public NiveauCompteIndicCompteEntity update(Long id, NiveauCompteIndicCompteEntity entity) throws Exception {
        if (!niveauCompteIndicCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        
    
        entity.setNiveauCompteIndicCompteId(id);
        return niveauCompteIndicCompteRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!niveauCompteIndicCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            niveauCompteIndicCompteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        niveauCompteIndicCompteRepository.deleteNiveauCompteIndicCompteByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public NiveauCompteIndicCompteEntity getOne(Long id) throws Exception {
        if (!niveauCompteIndicCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return niveauCompteIndicCompteRepository.findById(id).get();
    }


    @Override
    public List<NiveauCompteIndicCompteEntity> getAll() {

        List<NiveauCompteIndicCompteEntity> listNiveauCompteIndicCompte = new ArrayList<NiveauCompteIndicCompteEntity>();
        niveauCompteIndicCompteRepository.findAll().forEach(listNiveauCompteIndicCompte::add);
        return listNiveauCompteIndicCompte;
    }

	
	
	@Override
	public Page<NiveauCompteIndicCompteEntity> getAll(Pageable pageable) {
		Page<NiveauCompteIndicCompteEntity> profPage = niveauCompteIndicCompteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}



   @Transactional( rollbackFor  = SQLException.class)
   @Override
   public  NiveauCompteIndicCompteEntity addFereignKNiveauCompteIndicCompte (
    Long niveauCompteId,
    Long indicCompteId,
    Long niveauCompteIndicCompteId)  throws Exception {

        NiveauCompteIndicCompteEntity nCiC=null;
        NiveauCompteEntity nC=null;
        IndicCompteEntity iC=null;
           
        try{
            if (!niveauCompteRepository.findById(niveauCompteId).isPresent())
              throw new Exception("Unable to find  NiveauCompte with id " + niveauCompteId);
          
           
            if (!indicCompteRepository.findById(indicCompteId).isPresent())
                  throw new Exception("Unable to find indicCompte with id " + indicCompteId);
    
          
                  nCiC = niveauCompteIndicCompteRepository.getById(niveauCompteIndicCompteId);

                  nC= niveauCompteRepository.getById(niveauCompteId);
                  iC=indicCompteRepository.getById(indicCompteId);

          
                  nCiC.setNiveauCompte(nC);
                  nCiC.setIndicCompte(iC);




  
      }
      catch(SQLException sqlException){
         System.out.println(sqlException.getMessage());
      }
  
          return nCiC;
  
    }



}