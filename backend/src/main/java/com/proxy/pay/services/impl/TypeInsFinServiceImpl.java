package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.SwitchEntity;
import com.proxy.pay.entities.TypeInsFinEntity;
import com.proxy.pay.exception.ForeignKeyException;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.SwitchRepository;
import com.proxy.pay.repositories.TypeInsFinRepository;

import com.proxy.pay.services.TypeInsFinService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class TypeInsFinServiceImpl implements TypeInsFinService  , UniquenessService <TypeInsFinEntity, TypeInsFinRepository>{

    @Autowired
    private TypeInsFinRepository typeInsFinRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "typeInsFin" ;
    @Autowired
    private InsFinRepository insFinRepository;


    @Override
    public TypeInsFinEntity create(TypeInsFinEntity e) throws Exception {
       

            validateUniqueFields(e, typeInsFinRepository, Map.of(
                "typeInsFinCode", "findByTypeInsFinCode"
            ), entityName);
        return typeInsFinRepository.save(e);
    }
    
    @Override
    public TypeInsFinEntity update(Long id, TypeInsFinEntity entity) throws Exception {
        if (!typeInsFinRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        if ((!typeInsFinRepository.findById(id).get().getTypeInsFinCode().equals(entity.getTypeInsFinCode())) &&
        		!typeInsFinRepository.findByTypeInsFinCode(entity.getTypeInsFinCode()).isEmpty() )
            throw new Exception("Code " +entity.getTypeInsFinCode()+" dupliqué "); //+ entityName);
        
    
        entity.setTypeInsFinId(id);
        return typeInsFinRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!typeInsFinRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);

        if (insFinRepository.countByTypeInsFinId(id) > 0) {
            throw new ForeignKeyException("TypeInsFin", "InsFin");
        }

        typeInsFinRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        typeInsFinRepository.deleteTypeInsFinByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public TypeInsFinEntity getOne(Long id) throws Exception {
        if (!typeInsFinRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return typeInsFinRepository.findById(id).get();
    }


    @Override
    public List<TypeInsFinEntity> getAll() {

        List<TypeInsFinEntity> listActivite = new ArrayList<TypeInsFinEntity>();
        typeInsFinRepository.findAll().forEach(listActivite::add);
        return listActivite;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<TypeInsFinEntity> getAll(Pageable pageable) {
		Page<TypeInsFinEntity> profPage = typeInsFinRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}