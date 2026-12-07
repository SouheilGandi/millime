package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.exception.AlreadyExistsException;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.refacor.ApplicationCurrencyProvider;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.services.DeviseService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeviseServiceImpl implements DeviseService {

    @Autowired
    private DeviseRepository deviseRepository;

    @Lazy
    private final ApplicationCurrencyProvider currencyProvider;

    // @Value("${entity.name.partenaire}")
    private String entityName = "devise";

    @Override
    public DeviseEntity getCurrentDevise(){
        return currencyProvider.loadDevise();
    }

    @Override
    public DeviseEntity create(DeviseEntity entity) throws Exception {
        if (deviseRepository.findByDeviseCodeNumAndDeviseLangue(
            entity.getDeviseCodeNum(),entity.getDeviseLangue())!= null 
            ) {
            throw new MimException("CRUD", ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, "", "" );
        }
        if (deviseRepository.findByDeviseCodeAlphaAndDeviseLangue(
            entity.getDeviseCodeAlpha(),entity.getDeviseLangue())!= null 
            ) {
                throw new MimException("CRUD", ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, "", "" );
            }
        if (entity.isDeviseBoolPai() ){

            DeviseEntity d = deviseRepository.findFirstByDeviseBoolPaiTrueAndDeviseLangue(entity.getDeviseLangue());
            if (d!=null && !d.getDeviseCodeAlpha().equals(entity.getDeviseCodeAlpha())) 

            throw new MimException("CONF",4);

        }

        return deviseRepository.save(entity);
    }

    @Override
    public DeviseEntity update(Long id, DeviseEntity entity) throws Exception {
        if (!deviseRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        if ((!deviseRepository.findById(id).get().getDeviseCodeNum().equals(entity.getDeviseCodeNum()))
                && deviseRepository.findByDeviseCodeNumAndDeviseLangue(entity.getDeviseCodeNum(),entity.getDeviseLangue()) !=null )
                throw new MimException("CRUD", ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, "", "" );

        if ((!deviseRepository.findById(id).get().getDeviseCodeAlpha().equals(entity.getDeviseCodeAlpha()))
                && deviseRepository.findByDeviseCodeAlphaAndDeviseLangue (entity.getDeviseCodeAlpha(),entity.getDeviseLangue())  !=null )
                throw new MimException("CRUD", ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, "", "" );

        if (entity.isDeviseBoolPai()){
            
            DeviseEntity d = deviseRepository.findFirstByDeviseBoolPaiTrueAndDeviseLangue(entity.getDeviseLangue());
            if (d!=null && !d.getDeviseCodeAlpha().equals(entity.getDeviseCodeAlpha())) 

            throw new MimException("CONF",4);

        }

        entity.setDeviseId(id);
        return deviseRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!deviseRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        deviseRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        deviseRepository.deleteDeviseByIds(Arrays.asList(ids));
        return true;

    }

    @Override
    public DeviseEntity getOne(Long id) throws Exception {
        if (!deviseRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return deviseRepository.findById(id).get();
    }

    @Override
    public List<DeviseEntity> getAll() {

        List<DeviseEntity> listDevise = new ArrayList<DeviseEntity>();
        deviseRepository.findAll().forEach(listDevise::add);
        return listDevise;
    }

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // return ppRepository.findByNom(nom);
    // }

    @Override
    public Page<DeviseEntity> getAll(Pageable pageable) {
        Page<DeviseEntity> profPage = deviseRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

}