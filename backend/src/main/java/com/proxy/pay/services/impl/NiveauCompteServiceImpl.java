package com.proxy.pay.services.impl;

import java.util.*;

import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.NiveauCompteRepository;
import com.proxy.pay.services.NiveauCompteService;
import com.proxy.pay.services.UniquenessService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class NiveauCompteServiceImpl
        implements NiveauCompteService, UniquenessService<NiveauCompteEntity, NiveauCompteRepository> {

    @Autowired
    private NiveauCompteRepository niveauCompteRepository;

    // @Value("${entity.name.partenaire}")
    private String entityName = "NiveauCompte";

    @Override
    public NiveauCompteEntity create(NiveauCompteEntity e) throws Exception {
        validateUniqueFields(e, niveauCompteRepository, Map.of(
                "niveauCompteCode", "findByNiveauCompteCode"), entityName);
        if ( e.getNiveauCompteDsg()==null)
            throw new MimException("CRUD", 0,"Une valeur requise est nulle");

        return niveauCompteRepository.save(e);
    }

    @Override
    public NiveauCompteEntity update(Long id, NiveauCompteEntity entity) throws Exception {
        validateUniqueFieldsOnUpdate(id, entity, niveauCompteRepository, Map.of(
                "niveauCompteCode", "findByNiveauCompteCode"), entityName);

        entity.setNiveauCompteId(id);
        return niveauCompteRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try{
        validateEntityExists(id, niveauCompteRepository, entityName);

        niveauCompteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        niveauCompteRepository.deleteNiveauCompteByIds(Arrays.asList(ids));
        return true;

    }

    @Override
    public NiveauCompteEntity getOne(Long id) throws Exception {
        if (!niveauCompteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return niveauCompteRepository.findById(id).get();
    }

    @Override
    public List<NiveauCompteEntity> getAll() {

        List<NiveauCompteEntity> listNiveauCompte = new ArrayList<NiveauCompteEntity>();
        niveauCompteRepository.findAll().forEach(listNiveauCompte::add);
        return listNiveauCompte;
    }

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // return ppRepository.findByNom(nom);
    // }

    @Override
    public Page<NiveauCompteEntity> getAll(Pageable pageable) {
        Page<NiveauCompteEntity> profPage = niveauCompteRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

}