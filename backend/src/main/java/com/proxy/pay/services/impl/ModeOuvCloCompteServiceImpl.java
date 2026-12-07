package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.ModeCloCompteEntity;
import com.proxy.pay.entities.ModeOuvCloCompteEntity;
import com.proxy.pay.entities.ModeOuvCompteEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.exception.AlreadyExistsException;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.ModeCloCompteRepository;
import com.proxy.pay.repositories.ModeOuvCloCompteRepository;
import com.proxy.pay.repositories.ModeOuvCompteRepository;
import com.proxy.pay.repositories.NiveauCompteRepository;
import com.proxy.pay.services.ModeOuvCloCompteService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class ModeOuvCloCompteServiceImpl implements ModeOuvCloCompteService {

    @Autowired
    private ModeOuvCloCompteRepository modeOuvCloCompteRepository;


    // @Value("${entity.name.partenaire}")
     private  String entityName = "modeOuvCloCompte" ;
     
     @Autowired
     private ModeOuvCompteRepository modeOuvCompteRepo;

     @Autowired
     private ModeCloCompteRepository modeCloCompteRepo;

     @Autowired
     private NiveauCompteRepository niveauCompteRepo;

     


     @Override
     public List<NiveauCompteEntity> getNiveauxPossibles(String modeOuvCode) throws Exception {

        //  if (!modeOuvCloCompteRepository.findById(id).isPresent())
        //      throw new Exception("Unable to find " + entityName + " with id " + id);
         return modeOuvCloCompteRepository.findNiveauByModeOuverture(modeOuvCode);
     }
 
 

    @Override
    public ModeOuvCloCompteEntity create(ModeOuvCloCompteEntity entity) throws Exception {


        
        return modeOuvCloCompteRepository.save(entity);
    }
    
    @Override
    public ModeOuvCloCompteEntity update(Long id, ModeOuvCloCompteEntity entity) throws Exception {
        ModeOuvCloCompteEntity mode=null;
        if (!modeOuvCloCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        
    
        entity.setModeOuvCloCompteId(id);

        mode=modeOuvCloCompteRepository.findFirstByNiveauCompteAndModeOuvCompteAndModeCloCompte
        (entity.getNiveauCompte(), entity.getModeOuvCompte(), entity.getModeCloCompte());

        if (mode != null ){
            throw new AlreadyExistsException("Mode Ouv Clo existant pour le ", mode.getNiveauCompte().getNiveauCompteDsg());
        }

        return modeOuvCloCompteRepository.save(entity);
    }
    
    @Override
    public boolean delete(Long id) throws Exception {
         try {
        if (!modeOuvCloCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
       
       
       
            modeOuvCloCompteRepository.deleteById(id);
        return true;
         } catch (DataIntegrityViolationException e) {
             // Catch constraint violation and throw MimException with CRUD 3
             throw new MimException("CRUD", 3);
         }
    }

    @Override
    public ModeOuvCloCompteEntity getOne(Long id) throws Exception {
        if (!modeOuvCloCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return modeOuvCloCompteRepository.findById(id).get();
    }


    @Override
    public List<ModeOuvCloCompteEntity> getAll() {

        List<ModeOuvCloCompteEntity> listmodeOuvCloCompte = new ArrayList<ModeOuvCloCompteEntity>();
        modeOuvCloCompteRepository.findAll().forEach(listmodeOuvCloCompte::add);
        return listmodeOuvCloCompte;
    }

	@Override
	public Page<ModeOuvCloCompteEntity> getAll(Pageable pageable) {
		Page<ModeOuvCloCompteEntity> profPage = modeOuvCloCompteRepository.findAll(pageable);
		return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
	}


    @Transactional(rollbackFor = SQLException.class)
    @Override
    public
    ModeOuvCloCompteEntity addForeignKModeOCC(Long niveauCompteId, Long modeOuvCompteId, Long modeCloCompteId,
			Long modeOuvCloId)     throws Exception      
            
            {

        NiveauCompteEntity niveauCompte = null;
        ModeOuvCompteEntity modeOuvCompte;
        ModeCloCompteEntity modeCloCompte;
        ModeOuvCloCompteEntity modeOuvCloCompte=null,modeOuvCloCompte2 = null;

        try {
            if (!niveauCompteRepo.findById(niveauCompteId).isPresent())
                throw new Exception("Unable to find  NiveauCompte with id " + niveauCompteId);

            if (!modeOuvCloCompteRepository.findById(modeOuvCloId).isPresent())
                throw new Exception("Unable to find ModeOuvCloCompte with id " + modeOuvCloId);

            if (!modeOuvCompteRepo.findById(modeOuvCompteId).isPresent())
                throw new Exception("Unable to find modeOuvCompte with id " + modeOuvCompteId);

            if (!modeCloCompteRepo.findById(modeCloCompteId).isPresent())
                throw new Exception("Unable to find modeCloCompte with id " + modeCloCompteId);

            niveauCompte = niveauCompteRepo.getOne(niveauCompteId);
            modeOuvCompte = modeOuvCompteRepo.getOne(modeOuvCompteId);
            modeCloCompte = modeCloCompteRepo.getOne(modeCloCompteId);
            modeOuvCloCompte = modeOuvCloCompteRepository.getOne(modeOuvCloId);

            modeOuvCloCompte2=modeOuvCloCompteRepository.findFirstByNiveauCompteAndModeOuvCompteAndModeCloCompte
            (niveauCompte, modeOuvCompte, modeCloCompte);
            if (modeOuvCloCompte2!=null ){

                throw  new MimException("CRUD",  ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE);
            }


            modeOuvCloCompte.setNiveauCompte(niveauCompte);
            modeOuvCloCompte.setModeOuvCompte(modeOuvCompte);
            modeOuvCloCompte.setModeCloCompte(modeCloCompte);

            // modeOuvCloCompteRepository.save(modeOuvCloCompte);
        } catch (SQLException sqlException) {
            System.out.println(sqlException.getMessage());
            throw sqlException ;
        }

        return modeOuvCloCompte;

    }



    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        modeOuvCloCompteRepository.deleteModeOuvCloCompteByIds(Arrays.asList(ids));
        return true;

    }




  
}