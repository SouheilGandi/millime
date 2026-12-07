package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;


import com.proxy.pay.exception.MimException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.entities.ModeCloCompteEntity;
import com.proxy.pay.entities.ModeOuvCompteEntity;
import com.proxy.pay.repositories.ModeOuvCompteRepository;
import com.proxy.pay.repositories.ModeCloCompteRepository;
import com.proxy.pay.services.ActiviteService;
import com.proxy.pay.services.ModeCloCompteService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class ModeCloCompteServiceImpl implements ModeCloCompteService , UniquenessService <ModeCloCompteEntity, ModeCloCompteRepository> {

    @Autowired
    private ModeCloCompteRepository modeCloCompteRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "modeCloCompte" ;
     

    @Override
    public ModeCloCompteEntity create(ModeCloCompteEntity e) throws Exception {
        // if (!modeCloCompteRepository.findByModeCloCompteCode(entity.getModeCloCompteCode()).isEmpty())
        //     throw new Exception("Code " +entity.getModeCloCompteCode()+" dupliqué ");//+ entityName);


        validateUniqueFields(e, modeCloCompteRepository, Map.of(
            "modeCloCompteCode", "findByModeCloCompteCode"
    
        ), entityName);
        


      
        return modeCloCompteRepository.save(e);
    }
    
    @Override
    public ModeCloCompteEntity update(Long id, ModeCloCompteEntity entity) throws Exception {
        // if (!modeCloCompteRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!modeCloCompteRepository.findById(id).get().getModeCloCompteCode().equals(entity.getModeCloCompteCode())) &&
        // 		!modeCloCompteRepository.findByModeCloCompteCode(entity.getModeCloCompteCode()).isEmpty() )
        //     throw new Exception("Code " +entity.getModeCloCompteCode()+" dupliqué "); //+ entityName);
           
           
            validateUniqueFieldsOnUpdate(id, entity, modeCloCompteRepository, Map.of(
                "modeCloCompteCode", "findByModeCloCompteCode"
               
            ), entityName);
    
    
        entity.setModeCloCompteId(id);
        return modeCloCompteRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
        // if (!modeCloCompteRepository.findById(id).isPresent())
        //     throw new Exception("Unable to find " + entityName + " with id " + id);
          try {
        validateEntityExists(id, modeCloCompteRepository,entityName);
        modeCloCompteRepository.deleteById(id);
        return true;
          } catch (DataIntegrityViolationException e) {
              // Catch constraint violation and throw MimException with CRUD 3
              throw new MimException("CRUD", 3);
          }
    }

    @Override
    public boolean  deleteIDS(Long[] ids) throws Exception {

        modeCloCompteRepository.deleteModeCloCompteByIds(Arrays.asList(ids));
        return true;


    }

    @Override
    public ModeCloCompteEntity getOne(Long id) throws Exception {
        if (!modeCloCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return modeCloCompteRepository.findById(id).get();
    }


    @Override
    public List<ModeCloCompteEntity> getAll() {

        List<ModeCloCompteEntity> listmodeOuCompte = new ArrayList<ModeCloCompteEntity>();
        modeCloCompteRepository.findAll().forEach(listmodeOuCompte::add);
        return listmodeOuCompte;
    }

	@Override
	public Page<ModeCloCompteEntity> getAll(Pageable pageable) {
		Page<ModeCloCompteEntity> profPage = modeCloCompteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}

    @Autowired
    ModeOuvCompteRepository modeOuvCompteRepository;
    //@Autowired
   // ModeCloCompteRepository modeCloCompteRepository;

//     @Override
//     public ModeCloCompteEntity addModeOuvCompte (Long modeOuvCompteId, Long modeCloCompteId)  throws Exception {

//         ModeOuvCompteEntity modeOuv = null ;
//         ModeCloCompteEntity modeClo = null ;
    
//    // try{
//         if (!modeOuvCompteRepository.findById(modeOuvCompteId).isPresent())
//         	throw new Exception("Unable to find  Mode Ouv with id " + modeOuvCompteId);
        
//         if (!modeOuvCompteRepository.findById(modeCloCompteId).isPresent())
//             throw new Exception("Unable to find Mode Clo with id " +modeCloCompteId );

       
        

//             modeClo = modeCloCompteRepository.getOne(modeCloCompteId);
//             modeOuv = modeOuvCompteRepository.getOne(modeOuvCompteId);
        
//             modeClo.getModeOuvCompte().add(modeOuv);
       

//         //ppRepository.save(pp);
//  //   }
//   //  catch(SQLException sqlException){
//   //      System.out.println(sqlException.getMessage());
//   //  }

//         return       modeClo ;
        

//     }


    // @Transactional(rollbackFor = SQLException.class)
    // @Override
    // public ModeCloCompteEntity addFereignKMc(Long modeOuvCompteId, Long modeCloCompteId)
    //         throws Exception {

    //             ModeOuvCompteEntity  mo = null;
   
    //             ModeCloCompteEntity mc = null;

    //     try {
    //         if (!modeOuvCompteRepository.findById(modeOuvCompteId).isPresent())
    //             throw new Exception("Unable to find  modeOuvCompte with id " + modeOuvCompteId);

    //         if (!modeCloCompteRepository.findById(modeCloCompteId).isPresent())
    //             throw new Exception("Unable to find modeCloCompte with id " + modeCloCompteId);

          

    //         mo = modeOuvCompteRepository.getOne(modeOuvCompteId);
          
    //         mc = modeCloCompteRepository.getOne(modeCloCompteId);

    //         mc.getModeOuvCompte().add(mo);//   setModeOuvCompte(mo);
           

    //         // ppRepository.save(pp);
    //     } catch (SQLException sqlException) {
    //         System.out.println(sqlException.getMessage());
    //     }

    //     return mc;

    // }

  
}