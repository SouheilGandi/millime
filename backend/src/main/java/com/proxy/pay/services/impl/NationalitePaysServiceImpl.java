package com.proxy.pay.services.impl;

import java.util.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.entities.PaysEntity;
import com.proxy.pay.entities.NationalitePaysEntity;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.NationaliteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.PaysRepository;
import com.proxy.pay.repositories.NationalitePaysRepository;
import com.proxy.pay.repositories.NationaliteRepository;
import com.proxy.pay.services.NationalitePaysService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class NationalitePaysServiceImpl implements NationalitePaysService {

    @Autowired
    private NationalitePaysRepository nationalitePaysRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "nationalitePays" ;
     

    @Autowired
    PaysRepository paysRepository;
    
    @Autowired
    NationaliteRepository nationaliteRepository;
    
    @PersistenceContext
    private EntityManager entityManager;


    private PaysEntity resolvePays(PaysEntity pays) throws MimException {
        if (pays != null && pays.getPaysId() != null) {
            Optional<PaysEntity> optionalPays = paysRepository.findById(pays.getPaysId());
            return optionalPays.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }
 
    private NationaliteEntity resolveNationalite(NationaliteEntity nationalite) throws MimException {
        if (nationalite != null && nationalite.getNationaliteId() != null) {
            Optional<NationaliteEntity> optionalNationalite = nationaliteRepository.findById(nationalite.getNationaliteId());
            return optionalNationalite.orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
        }
        return null;
    }


    @Transactional
    @Override
    public NationalitePaysEntity create(NationalitePaysEntity nationalitePays) throws Exception {
        if (nationalitePays == null) {
             throw new  MimException ("valeur nationalite pays nulle");
        }
        PaysEntity pays = resolvePays(nationalitePays.getPays());
        NationaliteEntity nationalite = resolveNationalite(nationalitePays.getNationalite());
        NationalitePaysEntity managedOpp;

        nationalitePays.setPays(pays);
        nationalitePays.setNationalite(nationalite);

        managedOpp = entityManager.merge(nationalitePays);
        return managedOpp;
     
    }
        
    @Override
    public NationalitePaysEntity update(Long id, NationalitePaysEntity entity) throws Exception {
        if (!nationalitePaysRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);     
    
        entity.setNationalitePaysId(id);
        return nationalitePaysRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!nationalitePaysRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            nationalitePaysRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        nationalitePaysRepository.deleteNationalitePaysByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public NationalitePaysEntity getOne(Long id) throws Exception {
        if (!nationalitePaysRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return nationalitePaysRepository.findById(id).get();
    }


    @Override
    public List<NationalitePaysEntity> getAll() {

        List<NationalitePaysEntity> listNationalitePays = new ArrayList<NationalitePaysEntity>();
        nationalitePaysRepository.findAll().forEach(listNationalitePays::add);
        return listNationalitePays;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<NationalitePaysEntity> getAll(Pageable pageable) {
		Page<NationalitePaysEntity> profPage = nationalitePaysRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}




  
}