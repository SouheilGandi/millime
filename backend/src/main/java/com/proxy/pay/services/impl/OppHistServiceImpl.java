package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.OppEntity;
import com.proxy.pay.entities.OppHistEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.OppHistRepository;
import com.proxy.pay.repositories.OppRepository;
import com.proxy.pay.services.OppHistService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class OppHistServiceImpl implements OppHistService {

    @Autowired
    private OppHistRepository oppHistRepository;
    @Autowired
    private OppRepository oppRepository;



    // @Value("${entity.name.partenaire}")
     private  String entityName = "oppHist" ;
     

    @Override
    public OppHistEntity create(OppHistEntity oppHist) throws Exception {
 
        return oppHistRepository.save(oppHist);
    }
    
    @Override
    public OppHistEntity update(Long id, OppHistEntity entity) throws Exception {
        if (!oppHistRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);  
    
        entity.setOppHistId(id);
        return oppHistRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!oppHistRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            oppHistRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        oppHistRepository.deleteOppHistByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public OppHistEntity getOne(Long id) throws Exception {
        if (!oppHistRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return oppHistRepository.findById(id).get();
    }


    @Override
    public List<OppHistEntity> getAll() {

        List<OppHistEntity> listOppHist = new ArrayList<OppHistEntity>();
        oppHistRepository.findAll().forEach(listOppHist::add);
        return listOppHist;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<OppHistEntity> getAll(Pageable pageable) {
		Page<OppHistEntity> profPage = oppHistRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}