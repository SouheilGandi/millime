package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.proxy.pay.exception.MimException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.proxy.pay.controllers.FormeJuridiqueController;
import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.entities.FormeJuridiqueEntity;
import com.proxy.pay.entities.NationaliteEntity;
import com.proxy.pay.entities.PMEntity;

import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.SituationJudiciaireEntity;
import com.proxy.pay.entities.StatutCompteEntity;
import com.proxy.pay.entities.StatutWalletEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.repositories.ActiviteRepository;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.FormeJuridiqueRepository;
import com.proxy.pay.repositories.NationaliteRepository;
import com.proxy.pay.repositories.PMRepository;

import com.proxy.pay.repositories.PieceIdentiteRepository;

import com.proxy.pay.repositories.SituationJudiciaireRepository;
import com.proxy.pay.repositories.StatutCompteRepository;
import com.proxy.pay.repositories.StatutWalletRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.PMService;

@Service
public class PMServiceImpl implements PMService {


    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private NationaliteRepository nationaliteRepository;

    @Autowired
    private PMRepository pmRepository;

    @Autowired
    private WalletRepository walletRepo;

    @Autowired
    private DocInYRepository docInYRepo;

    @Autowired
    private ActiviteRepository activiteRepository;

    @Autowired
    private SituationJudiciaireRepository situationJudiciareRepository;
    @Autowired
    private FormeJuridiqueRepository formeJuridiqueRepository;
    @Autowired
    private PieceIdentiteRepository typePieceRepository;

    @Autowired
    CompteService compteService;

    @Autowired
    CompteRepository compteRepo;

    @Autowired
    WalletRepository  walletRepository;
    
    @Autowired
    StatutCompteRepository statutCompteRepo;

    @Autowired
    private StatutWalletRepository statutWalletRepo;
    // @Value("${entity.name.partenaire}")
    private String entityName = "pm";

    @Override
    public PMEntity create(PMEntity entity) throws Exception {
        // if (!ppRepository.findBy(entity.getCode(),
        // entity.getTypePartenaire()).isEmpty())
        // throw new Exception("The Code " +entity.getCode()+" is already used for "+
        // entityName);
        // System.out.println("pm service create called");
        return pmRepository.save(entity);
    }

    @Override
    public PMEntity update(Long id, PMEntity pm) throws Exception {
        if (!pmRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);


            if (pm.getPmDateFinActivite() != null) {

                DocInYEntity docInY=  docInYRepo.findFirstByPersonnemTituAndComptey_StatutCompte_StatutCompteCodeNot(pm, "FERME");
                CompteEntity cpte=docInY.getComptey();
                if (cpte != null) {
                   // WalletEntity wallet = cpte.getWallet();
                    WalletEntity wallet = walletRepository.findFirstByCompte(cpte);

                    StatutCompteEntity statuCompteFerme = statutCompteRepo.findFirstByStatutCompteCode("BLOQUE_C");
                    List<StatutWalletEntity> statuWalletFerme = statutWalletRepo.findByStatutWalletCode("BLOQUE_C");
    
                    cpte.setCompteCloDate(LocalDate.now());
                    cpte.setCompteCloMotif("Cessation ");
                    cpte.setStatutCompte(statuCompteFerme);
    
                    compteRepo.save(cpte);
    
                    wallet.setStatutWallet(statuWalletFerme.get(0));
                    walletRepo.save(wallet);

                    AgentEntity ag=agentRepository.findFirstByPersonnem(pm);
                    if (ag!=null){
                        ag.setAgentPaiDateFinRelation(pm.getPmDateFinActivite());
                        agentRepository.save(ag);
                    }
                
                }
    
            }

        pm.setPmId(id);
        return pmRepository.save(pm);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!pmRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        pmRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public PMEntity getOne(Long id) throws Exception {
        if (!pmRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return pmRepository.findById(id).get();
    }

    @Override
    public List<PMEntity> getAll() {

        List<PMEntity> listPP = new ArrayList<PMEntity>();
        pmRepository.findAll().forEach(listPP::add);
        return listPP;
    }

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // return ppRepository.findByNom(nom);
    // }

    @Override
    public Page<PMEntity> getAll(Pageable pageable) {
        Page<PMEntity> personneMPage = pmRepository.findAll(pageable);
        return new PageImpl<>(personneMPage.getContent(), pageable, personneMPage.getTotalElements());

    }

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public PMEntity addFereignKPM(Long nationaliteId, Long activiteId, Long pieceIdentiteId, Long situationJudiciaireId,
            Long formeJuridiqueId, Long pmId) throws Exception {

        NationaliteEntity nationalite = null;
        ActiviteEntity activite=null;
        SituationJudiciaireEntity situationJudiciaire=null;
        FormeJuridiqueEntity formeJuridique=null;
        PieceIdentiteEntity typePiece=null;
        PMEntity pm = null;

       // try {
            if (!nationaliteRepository.findById(nationaliteId).isPresent())
                throw new Exception("Unable to find  Nationalite with id " + nationaliteId);

            if (!pmRepository.findById(pmId).isPresent())
                throw new Exception("Unable to find PP with id " + pmId);

            if (!activiteRepository.findById(activiteId).isPresent())
                throw new Exception("Unable to find activite with id " + activiteId);

            if (!typePieceRepository.findById(pieceIdentiteId).isPresent())
                throw new Exception("Unable to find type piece with id " + pieceIdentiteId);

            if (!situationJudiciareRepository.findById(situationJudiciaireId).isPresent())
                throw new Exception("Unable to find situation Judiciaire with id " + situationJudiciaireId);

            if (!formeJuridiqueRepository.findById(formeJuridiqueId).isPresent())
                throw new Exception("Unable to find forme juridique with id " + formeJuridiqueId);

            nationalite = nationaliteRepository.getById(nationaliteId);
            activite = activiteRepository.getById(activiteId);
            
            typePiece = typePieceRepository.getById(pieceIdentiteId);typePiece.setPieceIdentiteId(pieceIdentiteId);
            typePiece =  entityManager.merge(typePiece);

            situationJudiciaire = situationJudiciareRepository.getById(situationJudiciaireId);
            formeJuridique = formeJuridiqueRepository.getById(formeJuridiqueId);
            pm = pmRepository.getById(pmId);

            pm.setNationalite(nationalite);
            pm.setActivite(activite);
            pm.setPieceIdentite(typePiece);
            pm.setSituationJudiciaire(situationJudiciaire);
            pm.setFormeJuridique(formeJuridique);

            // ppRepository.save(pp);
        // } catch (SQLException sqlException) {
        //     System.out.println(sqlException.getMessage());
        // }

        return pm;

    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {
        pmRepository.deletePersonnemByIds(Arrays.asList(ids));
        return true;
    }

    @Override
    public PMEntity findByPmNoPieceIdentite(String pmNoPieceIdentite) {
        return pmRepository.findByPmNoPieceIdentite(pmNoPieceIdentite);
    }

    @Override
    public  PMEntity findByPmNoTel(String ppNoTel){

        return pmRepository.findFirstByPmNoTel(ppNoTel);

    };


}
