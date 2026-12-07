package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.exception.MimException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.entities.ComEntity;
import com.proxy.pay.entities.PalierEntity;
import com.proxy.pay.helpers.IntervalManager;
import com.proxy.pay.repositories.PalierRepository;
import com.proxy.pay.repositories.ComRepository;
import com.proxy.pay.services.PalierService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
public class PalierServiceImpl implements PalierService {

    @Autowired
    private PalierRepository palierRepository;

    @Autowired
    private IntervalManager intervalManager;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "palier" ;
     @PersistenceContext
     private EntityManager entityManager;
     

    @Override
    @Transactional 
    public PalierEntity create(PalierEntity palier) throws Exception {

       // ComEntity com=entityManager.merge(palier.getCom());
        PalierEntity resultpal=null,pal= entityManager.merge(palier);

        if (pal.getCom().getTypeOp().getTypeOpMontMaxAutorise().compareTo(palier.getComPalierBorneSup()) < 0 ){
            log.error("ComPalierBorneSup sup to TypeOpMontMaxAutorise" );

        }


       resultpal= palierRepository.save(pal);

       intervalManager.setPalierRepository(palierRepository);   
       intervalManager.checkIntervals(resultpal);
       return resultpal;
    }
    
    @Override
    public PalierEntity update(Long id, PalierEntity palier) throws Exception {

        if (!palierRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
             
    
        List<PalierEntity> paliers = null;//  new ArrayList<PalierEntity>();
        paliers= palierRepository.findByComOrderByComPalierNo(palier.getCom());
        intervalManager.setIntervals(paliers); 
        intervalManager.setPalierRepository(palierRepository);   
        
        palier.setComPalierId(id);
        

        PalierEntity p=intervalManager.updateInterval(palier);
        return intervalManager.checkIntervals(p);

    }
    
    @Override
    @Transactional
    public boolean delete(Long id) throws Exception {
try {
        PalierEntity palier=null;
        if (!palierRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        else
            palier=getOne(id);

        List<PalierEntity> paliers = null;//  new ArrayList<PalierEntity>();
        paliers= palierRepository.findByComOrderByComPalierNo(palier.getCom());


        Collections.sort(paliers, (p1, p2) -> {
            return p2.getComPalierBorneInf().compareTo ( p1.getComPalierBorneInf() )> 0 ?-1:1;
        });
        int i=paliers.indexOf(palier);


        if (i==paliers.size()-1 && paliers.size()>1){
            paliers.get(i-1).setComPalierBorneSup (  paliers.get(i).getComPalierBorneSup() );
          //  paliers.get(i-1).setComPalierConstante (  paliers.get(i).getComPalierConstante() );
          //  paliers.get(i-1).setComPalierCoefDirect (  paliers.get(i).getComPalierCoefDirect() );

            palierRepository.delete(paliers.get(paliers.size()-1));
            return true;
        }

        palier.setComPalierBorneSup(paliers.get(i+1).getComPalierBorneSup());
        palier.setComPalierConstante(paliers.get(i+1).getComPalierConstante());
        palier.setComPalierCoefDirect(paliers.get(i+1).getComPalierCoefDirect());

        for(int j=i+1;j<paliers.size()-1;j++){
            //paliers.set(j,paliers.get(j+1));

            paliers.get(j).setComPalierBorneInf(paliers.get(j+1).getComPalierBorneInf());
        //    paliers.get(j).setComPalierNo(paliers.get(j+1).getComPalierNo());

            paliers.get(j).setComPalierBorneSup(paliers.get(j+1).getComPalierBorneSup());
            paliers.get(j).setComPalierConstante(paliers.get(j+1).getComPalierConstante());
            paliers.get(j).setComPalierCoefDirect(paliers.get(j+1).getComPalierCoefDirect());

        }


        palierRepository.delete(paliers.get(paliers.size()-1));
            
        return true;
} catch (DataIntegrityViolationException e) {
    // Catch constraint violation and throw MimException with CRUD 3
    throw new MimException("CRUD", 3);
}
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        palierRepository.deletePalierByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public PalierEntity getOne(Long id) throws Exception {
        if (!palierRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return palierRepository.findById(id).get();
    }


    @Override
    public List<PalierEntity> getAll() {

        List<PalierEntity> listPalier = new ArrayList<PalierEntity>();
        palierRepository.findAll().forEach(listPalier::add);
        return listPalier;
    }

	// @Override
	// public List<PPEntity> findByNomPP(String nom) {
	// 	return ppRepository.findByNom(nom);
	// }
	
	@Override
	public Page<PalierEntity> getAll(Pageable pageable) {
		Page<PalierEntity> profPage = palierRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}

    @Autowired
    ComRepository comRepo;

    @Autowired
    PalierRepository palierRepo;

  

    @Override
    //@Transactional(  rollbackFor  = SQLException.class)
    public PalierEntity addFereignKPalier(Long comId, Long PalierId) throws Exception {
       
        ComEntity com = null;
        PalierEntity palier = null;
 

  //      try {
            if (!comRepo.findById(comId).isPresent())
                throw new Exception("Unable to find  Com with id " + comId);

            palier = palierRepo.getById(PalierId);
            // com = comRepo.getById(comId);
            // com=entityManager.merge(com);
            // palier=entityManager.merge(palier);


            
            // palier.setCom(com);
       
            // entityManager.persist(com);
            // entityManager.persist(palier);
        // } catch (SQLException sqlException) {
        //     System.out.println(sqlException.getMessage());
        // }
        return palier;
    }




  
}