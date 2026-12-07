package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.entities.NationaliteEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.ProfessionEntity;
import com.proxy.pay.entities.StatutCompteEntity;
import com.proxy.pay.entities.StatutWalletEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.NationaliteRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.ProfessionRepository;
import com.proxy.pay.repositories.StatutCompteRepository;
import com.proxy.pay.repositories.StatutWalletRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.PPService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PPServiceImpl implements PPService {
    @Autowired
    private NationaliteRepository nationaliteRepository;

    @Autowired
    private PPRepository ppRepository;

    @Autowired
    private ProfessionRepository professionRepository;

    @Autowired
    private PieceIdentiteRepository typePieceRepository;

    @Autowired
    private StatutWalletRepository statutWalletRepo;

    @Autowired
    private WalletRepository walletRepo;

    @Autowired
    private DocInYRepository docInYRepo;

    // @Value("${entity.name.partenaire}")
    private String entityName = "pp";



    @Override
    public PPEntity create(PPEntity entity) throws Exception {
        PPEntity pp = ppRepository.findByPpNoPieceIdentite(entity.getPpNoPieceIdentite());
       
        if (pp != null) {
            log.info("Millime bkend pp already exists !");
            return pp;
        } else {

            log.info("Millime bkend creating new pp");
            return ppRepository.save(entity);
        }
    }

    @Autowired
    private AgentRepository agentRepository;

    @Override
    public PPEntity update(Long id, PPEntity pp) throws Exception {
        if (!ppRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        // if ((!ppRepository.findById(id).get().getIdPP().equals(entity.getCode())) &&
        // !ppRepository.findById(entity.getIdPP(),
        // entity.getTypePartenaire()).isEmpty() )
        // throw new Exception("The Code " +entity.getIdPP()+" is already used for "+
        // entityName);

        pp.setPpId(id);

        if (pp.getPpDateDeces() != null) {

            DocInYEntity docInY=  docInYRepo.findFirstByPersonnepTituAndComptey_StatutCompte_StatutCompteCodeNot(pp, "FERME");
            boolean mandataire=false;
            if (docInY == null) {
                
                
                docInY=  docInYRepo.findFirstByPersonnepMandAndComptey_StatutCompte_StatutCompteCodeNot(pp, "FERME");
                mandataire=true;
            }
            if (docInY != null) {
                
                CompteEntity cpte=docInY.getComptey();
                //WalletEntity wallet = cpte.getWallet();
                WalletEntity wallet = walletRepo.findFirstByCompte(cpte);

               

                StatutCompteEntity statuCompteFerme = statutCompteRepo.findFirstByStatutCompteCode("BLOQUE_D");
                List<StatutWalletEntity> statuWalletFerme = statutWalletRepo.findByStatutWalletCode("BLOQUE_D");

                cpte.setCompteCloDate(LocalDate.now());
                cpte.setCompteCloMotif("DECES");
                cpte.setStatutCompte(statuCompteFerme);

                compteRepo.save(cpte);

                wallet.setStatutWallet(statuWalletFerme.get(0));
                walletRepo.save(wallet);
                AgentEntity ag=agentRepository.findFirstByPersonnep(pp);
                if (ag!=null){
                    ag.setAgentPaiDateFinRelation(pp.getPpDateDeces());
                    agentRepository.save(ag);
                }
            }

        }
        return ppRepository.save(pp);
    }

    @Autowired
    CompteService compteService;

    @Autowired
    CompteRepository compteRepo;
    
    @Autowired
    StatutCompteRepository statutCompteRepo;

    @Override
    public boolean delete(Long id) throws Exception {
        try{
        if (!ppRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        ppRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public PPEntity getOne(Long id) throws Exception {
        if (!ppRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return ppRepository.findById(id).get();
    }

    @Override
    public List<PPEntity> getAll() {

        List<PPEntity> listPP = new ArrayList<PPEntity>();
        ppRepository.findAll().forEach(listPP::add);
        return listPP;
    }

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // return ppRepository.findByNom(nom);
    // }

    @Override
    public Page<PPEntity> getAll(Pageable pageable) {
        Page<PPEntity> personnePPage = ppRepository.findAll(pageable);
        return new PageImpl<>(personnePPage.getContent(), pageable, personnePPage.getTotalElements());

    }


    @Transactional(rollbackFor = SQLException.class)
    @Override
    public PPEntity addFereignKPP(Long nationaliteId, Long professionId, Long PieceIdentiteId, Long pPId)
            throws Exception {

        NationaliteEntity nationalite = null;
        ProfessionEntity profession;
        PieceIdentiteEntity typePiece;
        PPEntity pp = null;

        try {
            if (!nationaliteRepository.findById(nationaliteId).isPresent()){
                this.entityName="Nationalite";
                throw new Exception("Unable to find  Nationalite with id " + nationaliteId);


            }

            if (!ppRepository.findById(pPId).isPresent())
                throw new Exception("Unable to find PP with id " + pPId);

            if (!professionRepository.findById(professionId).isPresent())
                throw new Exception("Unable to profession with id " + professionId);

            if (!typePieceRepository.findById(PieceIdentiteId).isPresent())
                throw new Exception("Unable to find type piece with id " + PieceIdentiteId);

            nationalite = nationaliteRepository.getOne(nationaliteId);
            profession = professionRepository.getOne(professionId);
            typePiece = typePieceRepository.getOne(PieceIdentiteId);
            pp = ppRepository.getOne(pPId);

            pp.setNationalite(nationalite);
            pp.setProfession(profession);
            pp.setPieceIdentite(typePiece);

            // ppRepository.save(pp);
        } catch (SQLException sqlException) {
            System.out.println(sqlException.getMessage());
        }

        return pp;

    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        ppRepository.deletePersonnepByIds(Arrays.asList(ids));
        return true;

    }

    @Override
    public PPEntity findBypNoPieceIdentite(String ppNoPieceIdentite,String Code) {

        return ppRepository.findByPpNoPieceIdentite(ppNoPieceIdentite);
    }

    @Override
    public PPEntity findByPpNoTelMobile(String ppNoTelMobile) {

        return ppRepository.findFirstByPpNoTelMobile(ppNoTelMobile);

    }

}
