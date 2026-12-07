package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.PaysEntity;
import com.proxy.pay.entities.SwitchEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.PaysRepository;
import com.proxy.pay.repositories.SwitchRepository;
import com.proxy.pay.services.SwitchService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class SwitchServiceImpl implements SwitchService , UniquenessService <SwitchEntity, SwitchRepository>{

    @Autowired
    private SwitchRepository switchRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "switch" ;
     

    @Override
    public SwitchEntity create(SwitchEntity e) throws Exception {
    

            validateUniqueFields(e, switchRepository, Map.of(
                "switchPaiCode", "findBySwitchPaiCode"
            ), entityName);
    

        return switchRepository.save(e);
    }
    
    @Override
    public SwitchEntity update(Long id, SwitchEntity entity) throws Exception {
        if (!switchRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        if ((!switchRepository.findById(id).get().getSwitchPaiCode().equals(entity.getSwitchPaiCode())) &&
        		!switchRepository.findBySwitchPaiCode(entity.getSwitchPaiCode()).isEmpty() )
            throw new Exception("Code " +entity.getSwitchPaiCode()+" dupliqué "); //+ entityName);
        
    
        entity.setSwitchPaiId(id);
        return switchRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!switchRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            switchRepository.deleteById(id);
        return true;
    } catch (
    DataIntegrityViolationException e) {
        // Catch constraint violation and throw MimException with CRUD 3
        throw new MimException("CRUD", 3);
    }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        switchRepository.deleteSwitchByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public SwitchEntity getOne(Long id) throws Exception {
        if (!switchRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return switchRepository.findById(id).get();
    }


    @Override
    public List<SwitchEntity> getAll() {

        List<SwitchEntity> listSwitch = new ArrayList<SwitchEntity>();
        switchRepository.findAll().forEach(listSwitch::add);
        return listSwitch;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<SwitchEntity> getAll(Pageable pageable) {
		Page<SwitchEntity> profPage = switchRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}