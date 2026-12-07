package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.NationaliteEntity;
import com.proxy.pay.entities.StatutUniteOrgEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.NationaliteRepository;
import com.proxy.pay.repositories.StatutUniteOrgRepository;
import com.proxy.pay.services.NationaliteService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class NationaliteServiceImpl implements NationaliteService , UniquenessService <NationaliteEntity, NationaliteRepository>{

    @Autowired
    private NationaliteRepository nationaliteRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "nationalite" ;
     

    @Override
    public NationaliteEntity create(NationaliteEntity e) throws Exception {

            validateUniqueFields(e, nationaliteRepository, Map.of(
                "nationaliteCodeNum", "findByNationaliteCodeNum",
                "nationaliteCodeAlpha", "findByNationaliteCodeAlpha"        
            ), entityName);
        return nationaliteRepository.save(e);
    }
    

    @Override
    public NationaliteEntity update(Long id, NationaliteEntity entity) throws Exception {

        validateUniqueFieldsOnUpdate(id, entity, nationaliteRepository, Map.of(
            "nationaliteCodeNum", "findByNationaliteCodeNum",
            "nationaliteCodeAlpha", "findByNationaliteCodeAlpha"  
        ), entityName);
    
        entity.setNationaliteId(id);
    
        // Save updated entity
        return nationaliteRepository.save(entity);
    }
    
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        validateEntityExists(id, nationaliteRepository,entityName);  

        nationaliteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        nationaliteRepository.deleteNationaliteByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public NationaliteEntity getOne(Long id) throws Exception {
        if (!nationaliteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return nationaliteRepository.findById(id).get();
    }


    @Override
    public List<NationaliteEntity> getAll() {

        List<NationaliteEntity> listNationalite = new ArrayList<NationaliteEntity>();
        nationaliteRepository.findAll().forEach(listNationalite::add);
        return listNationalite;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<NationaliteEntity> getAll(Pageable pageable) {
		Page<NationaliteEntity> profPage = nationaliteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}