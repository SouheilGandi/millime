package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.proxy.pay.exception.MimException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.proxy.pay.entities.AgenceEntity;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.NationaliteEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.ProfessionEntity;
import com.proxy.pay.entities.StatutCompteEntity;
import com.proxy.pay.entities.StatutUniteOrgEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.repositories.AgenceRepository;
import com.proxy.pay.repositories.CaisseRepository;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.NationaliteRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.ProfessionRepository;
import com.proxy.pay.repositories.StatutCompteRepository;
import com.proxy.pay.repositories.StatutUniteOrgRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.CaisseService;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DeviseService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.UniquenessService;
import com.proxy.pay.services.UniteGestionService;

@Service
public class UniteGestionServiceImpl implements UniteGestionService  , UniquenessService <UniteGestionEntity, UniteGestionRepository>  {
    @Autowired
    private AgenceRepository agenceRepository;

    @Autowired
    private UniteGestionRepository uniteGestionRepository;

    @Autowired
    private StatutUniteOrgRepository statutUniteOrgRepository;
    
    private String entityName = "uniteGestion";

    @Override
    public UniteGestionEntity create(UniteGestionEntity e) throws Exception {
        // if (!ppRepository.findBy(entity.getCode(),
        // entity.getTypePartenaire()).isEmpty())
        // throw new Exception("The Code " +entity.getCode()+" is already used for "+
        // entityName);
        System.out.println(e);

        validateUniqueFields(e, uniteGestionRepository, Map.of(
            "uniteGestionCode", "findByUniteGestionCode"
    
        ), entityName);
        

        return uniteGestionRepository.save(e);
    }

    @Override
    public UniteGestionEntity update(Long id, UniteGestionEntity pp) throws Exception {
        if (!uniteGestionRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!ppRepository.findById(id).get().getIdPP().equals(entity.getCode())) &&
        // !ppRepository.findById(entity.getIdPP(),
        // entity.getTypePartenaire()).isEmpty() )
        // throw new Exception("The Code " +entity.getIdPP()+" is already used for "+
        // entityName);

        pp.setUniteGestionId(id);

        return uniteGestionRepository.save(pp);
    }

    // @Autowired
    // DeviseService deviseService;

    // @Autowired
    // UniteGestionRepository uniteGestionRepo;
    
    
    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!uniteGestionRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
            uniteGestionRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public UniteGestionEntity getOne(Long id) throws Exception {
        if (!uniteGestionRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return uniteGestionRepository.findById(id).get();
    }

    @Override
    public List<UniteGestionEntity> getAll() {

        List<UniteGestionEntity> listUniteG = new ArrayList<UniteGestionEntity>();
        uniteGestionRepository.findAll().forEach(listUniteG::add);
        return listUniteG;
    }

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // return ppRepository.findByNom(nom);
    // }

    @Override
    public Page<UniteGestionEntity> getAll(Pageable pageable) {
        Page<UniteGestionEntity> personnePPage = uniteGestionRepository.findAll(pageable);
        return new PageImpl<>(personnePPage.getContent(), pageable, personnePPage.getTotalElements());

    }

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public UniteGestionEntity addFereignKUG(Long agenceId, Long statutId, Long uniteGestionId)
            throws Exception {

        AgenceEntity agence = null;            
        UniteGestionEntity ug = null;
        StatutUniteOrgEntity statut = null;

       // try {
            if (!agenceRepository.findById(agenceId).isPresent())
                throw new Exception("Unable to find Agence with id " + agenceId);

            
            agence = agenceRepository.getOne(agenceId);
            statut = statutUniteOrgRepository.getById(statutId);       
            ug = uniteGestionRepository.getOne(uniteGestionId);

            ug.setAgence(agence);
            ug.setStatut(statut);

            
          

            // ppRepository.save(pp);
        // } catch (SQLException sqlException) {
        //     System.out.println(sqlException.getMessage());
        // }

        return ug;

    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        uniteGestionRepository.deleteUniteGestionByIds(Arrays.asList(ids));
        return true;

    }


}
