package com.proxy.pay.services.impl;

import java.util.*;


import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.entities.CategorieAgentPaiEntity;
import com.proxy.pay.entities.ModeOuvCompteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.ActiviteRepository;
import com.proxy.pay.repositories.CategorieAgentPaiRepository;
import com.proxy.pay.repositories.ModeOuvCompteRepository;
import com.proxy.pay.services.ActiviteService;
import com.proxy.pay.services.ModeOuvCompteService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class ModeOuvCompteServiceImpl implements ModeOuvCompteService , UniquenessService <ModeOuvCompteEntity, ModeOuvCompteRepository> {

    @Autowired
    private ModeOuvCompteRepository modeOuvCompteRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "modeOuvCompte" ;
     

    @Override
    public ModeOuvCompteEntity create(ModeOuvCompteEntity e) throws Exception {
        // if (!modeOuvCompteRepository.findByModeOuvCompteCode(entity.getModeOuvCompteCode()).isEmpty())
        //     throw new Exception("Code " +entity.getModeOuvCompteCode()+" dupliqué ");//+ entityName);
      



        validateUniqueFields(e, modeOuvCompteRepository, Map.of(
            "modeOuvCompteCode", "findByModeOuvCompteCode"
    
        ), entityName);
        
 
    
        return modeOuvCompteRepository.save(e);
    }
    
    @Override
    public ModeOuvCompteEntity update(Long id, ModeOuvCompteEntity entity) throws Exception {
        // if (!modeOuvCompteRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!modeOuvCompteRepository.findById(id).get().getModeOuvCompteCode().equals(entity.getModeOuvCompteCode())) &&
        // 		!modeOuvCompteRepository.findByModeOuvCompteCode(entity.getModeOuvCompteCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getModeOuvCompteCode()+" dupliqué "); //+ entityName);
        


            validateUniqueFieldsOnUpdate(id, entity, modeOuvCompteRepository, Map.of(
                "modeOuvCompteCode", "findByModeOuvCompteCode"
               
            ), entityName);
    
    
        entity.setModeOuvCompteId(id);
        return modeOuvCompteRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!modeOuvCompteRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
         try {
            validateEntityExists(id, modeOuvCompteRepository,entityName);
            modeOuvCompteRepository.deleteById(id);
        return true;
         } catch (DataIntegrityViolationException e) {
             // Catch constraint violation and throw MimException with CRUD 3
             throw new MimException("CRUD", 3);
         }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        modeOuvCompteRepository.deleteModeOuvCompteByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public ModeOuvCompteEntity getOne(Long id) throws Exception {
        if (!modeOuvCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return modeOuvCompteRepository.findById(id).get();
    }


    @Override
    public List<ModeOuvCompteEntity> getAll() {

        List<ModeOuvCompteEntity> listmodeOuCompte = new ArrayList<ModeOuvCompteEntity>();
        modeOuvCompteRepository.findAll().forEach(listmodeOuCompte::add);
        return listmodeOuCompte;
    }

	@Override
	public Page<ModeOuvCompteEntity> getAll(Pageable pageable) {
		Page<ModeOuvCompteEntity> profPage = modeOuvCompteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}