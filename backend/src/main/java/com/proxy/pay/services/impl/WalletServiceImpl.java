package com.proxy.pay.services.impl;

import java.sql.SQLException;
import java.util.*;

import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.CompteExtended;
import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.StatutWalletEntity;
import com.proxy.pay.entities.TypeWalletEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.PMRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.StatutWalletRepository;
import com.proxy.pay.repositories.TypeWalletRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.WalletService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletServiceImpl implements WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private StatutWalletRepository statutWalletRepository;

    // @Value("${entity.name.partenaire}")
    private String entityName = "wallet";

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    CompteService compteService;


    @Autowired
    private TypeWalletRepository typeWalletRepository;

    @Override
    public WalletEntity create(WalletEntity entity) throws Exception {
        if (!walletRepository.findByWalletNo(entity.getWalletNo()).isEmpty())
            throw new Exception("Wallet  dupliqué ");// + entityName);

        return walletRepository.save(entity);
    }

    @Override
    public WalletEntity update(Long id, WalletEntity entity) throws Exception {
        if (!walletRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);

        entity.setWalletId(id);
        return walletRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!walletRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        walletRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public WalletEntity getOne(Long id) throws Exception {
        if (!walletRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return walletRepository.findById(id).get();
    }

    @Override
    public List<WalletEntity> getAll() {

        List<WalletEntity> listActivite = new ArrayList<WalletEntity>();
        walletRepository.findAll().forEach(listActivite::add);
        return listActivite;
    }

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // return ppRepository.findByNom(nom);
    // }

    @Override
    public Page<WalletEntity> getAll(Pageable pageable) {
        Page<WalletEntity> profPage = walletRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public WalletEntity addFereignKWallet(Long compteId, Long walletId) throws Exception {

        CompteEntity compte = null;
        WalletEntity wallet = null;
        StatutWalletEntity statutWallet = null;
        TypeWalletEntity typeWallet = null;

        try {
            if (!compteRepository.findById(compteId).isPresent())
                throw new Exception("Unable to find compte with id " + compteId);
            if (!walletRepository.findById(walletId).isPresent())
                throw new Exception("Unable to find wallet with id " + walletId);

            compte = compteRepository.getById(compteId);
            wallet = walletRepository.getById(walletId);
            statutWallet=statutWalletRepository.findFirstByStatutWalletCode("ACTIF") ;
            typeWallet=typeWalletRepository.findFirstByTypeWalletCode("01") ;
            wallet.setStatutWallet(statutWallet);
            wallet.setTypeWallet(typeWallet);
            wallet.setCompte(compte);  
            compteService.initIndicateursCompte(compte);
                
        } catch (SQLException sqlException) {
            // System.out.println(sqlException.getMessage());
        }
        return wallet;
    }

    @Autowired
    PPRepository ppRepo;

    @Autowired
    PMRepository pmRepo;

    @Autowired
    CompteRepository compteRepo;

    @Autowired
    WalletRepository walletRepo;

    @Autowired
    DocInYRepository docInYRepo;

    @Override
    public WalletEntity getWalletByCin(String cin) {

        PPEntity pp= ppRepo.findByPpNoPieceIdentite(cin);
        CompteEntity compte=null;

        if (pp!=null){
            DocInYEntity docInY=  docInYRepo.findFirstByPersonnepTituAndComptey_StatutCompte_StatutCompteCodeNot(pp, "FERME");

            if (docInY!=null )
                 compte= docInY.getComptey();//compteRepo.findFirstByPersonnePTitu(pp);    
                 
            if (compte!=null )
                return walletRepo.findFirstByCompte( compte);

        } 
        
        return null;
    }


    @Override
    public WalletEntity getWalletByRNE(String rne) {
        PMEntity pm= pmRepo.findByPmNoPieceIdentite(rne);

        DocInYEntity docInY=  docInYRepo.findFirstByPersonnemTituAndComptey_StatutCompte_StatutCompteCodeNot(pm, "FERME");

        CompteEntity compte= docInY.getComptey();//      compteRepo.findFirstByPersonneMTitu(pm);
        return walletRepo.findFirstByCompte( compte);

    }

    @Override
    public WalletEntity getWalletByCodeAndNumId(String code, String numId) {

        PPEntity pp=null;
        PMEntity pm=null;
        DocInYEntity docInY=null;


        pp= ppRepo.findByPpNoPieceIdentiteAndPieceIdentite_PieceIdentiteCode(numId,code);
        if (pp==null){
            pm= pmRepo.findByPmNoPieceIdentiteAndPieceIdentite_PieceIdentiteCode(numId,code);
            if (pm!=null)
                docInY=  docInYRepo.findFirstByPersonnemTituAndComptey_StatutCompte_StatutCompteCodeNot(pm, "FERME");
        }
        else{
            docInY=  docInYRepo.findFirstByPersonnepTituAndComptey_StatutCompte_StatutCompteCodeNot(pp, "FERME");
        }

        

        CompteEntity compte= (docInY!=null)? docInY.getComptey():null;//      compteRepo.findFirstByPersonneMTitu(pm);

        return walletRepo.findFirstByCompte( compte);

    }


    @Override
    public String getNoTelGestionEtat(String tel){

        // PPEntity pp= ppRepo.findFirstByPpNoTelMobile(tel);
        // PMEntity pm=  pmRepo.findFirstByPmNoTel(tel);
        WalletEntity wallet=    walletRepo.findFirstByWalletNoTelGestion(tel);

        if (wallet!=null)
            return tel;
        else



        return null;
    }

    @Override
    public  WalletEntity getWalletByNoTelGestion(String tel){


        WalletEntity wallet=    
        walletRepo.findFirstByWalletNoTelGestionAndStatutWallet_StatutWalletCodeNot(tel,"FERMEE") ;

        if (wallet!=null )
            return wallet;
        else{
            return walletRepo.findFirstByWalletNoTelGestionAndStatutWallet_StatutWalletCode(tel,"FERMEE") ;

        }

    }

    public String getEmailGestionEtat(String email){

        // PPEntity pp= ppRepo.findFirstByPpNoTelMobile(tel);
        // PMEntity pm=  pmRepo.findFirstByPmNoTel(tel);
        WalletEntity wallet=    walletRepo.findFirstByWalletEmailGestion(email);

        if (wallet!=null)
            return email;
        else



        return null;
    }


    @Override
    public CompteExtended findFirstByNumTelGestion( String telgestion) throws MimException{

        WalletEntity wallet = getWalletByNoTelGestion(telgestion);

        CompteEntity cp = null;
        CompteExtended cpResponse = null;
        if (wallet != null) {
            cp = wallet.getCompte();

            List<DocInYEntity> docs = docInYRepo.findByComptey(cp);
            Optional<DocInYEntity> opdociny = docs.stream()
                    .filter(d -> Objects.nonNull(d.getPersonnepMand())).findFirst();

            Optional<DocInYEntity> opdociny2 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnepTitu() )).findFirst();
                    
            Optional<DocInYEntity> opdociny3 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnemTitu() )).findFirst();

            DocInYEntity dociny, dociny2, dociny3;
            PPEntity ppMand=null,ppTitu=null;
            PMEntity pmTitu=null;

            if (opdociny.isPresent())  {dociny=opdociny.get(); ppMand=dociny.getPersonnepMand(); }
            if (opdociny2.isPresent()) {dociny2=opdociny2.get(); ppTitu=dociny2.getPersonnepTitu(); }
            if (opdociny3.isPresent()) {dociny3=opdociny3.get(); pmTitu=dociny3.getPersonnemTitu(); }        

            if (ppMand==null && ppTitu!=null) ppMand=ppTitu;
            // docs.forEach(d->System.out.println(d.getDocinx().getDocInCode()));
           
            cpResponse=CompteExtended.builder()
            .personnePTitu(ppTitu)
            .personneMTitu(pmTitu)
            .personnePMand(ppMand)
            .niveauCompte(cp.getNiveauCompte())
            .compteRib(cp.getCompteRib())
            .modeOuvCompte(cp.getModeOuvCompte())
            .compteOuvDate(cp.getCompteOuvDate())
            .compteIntitule(cp.getCompteIntitule())
            .compteOuvInfo(cp.getCompteOuvInfo())
            .statutCompte(cp.getStatutCompte())
            .devise(cp.getDevise())

            .compteId(cp.getCompteId())
            .wallet(wallet)
            .compteSolde( compteService.getSoldeByIndicateur(cp).floatValue())
            .build();

        }

        return cpResponse;
    }


}