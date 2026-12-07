package com.proxy.pay.services.impl;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;


import com.proxy.pay.entities.*;
import com.proxy.pay.repositories.*;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import feign.Feign;
import feign.Response;
import feign.form.FormData;
import feign.form.spring.SpringFormEncoder;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

//import com.jayway.jsonpath.Option;
import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.GetDocument;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.services.CaisseService;
import com.proxy.pay.services.CompteService;

@Slf4j
@Service
public class CompteServiceImpl implements CompteService {



    @Value("${url.pdfGenerated}")
    String urlPdfGenerated;
    @Autowired
    private RibSequenceRepository ribSequenceRepository;
    @Autowired
    private StatutCompteRepository statutCompteRepository;

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private NiveauCompteRepository niveauCompteRepository;

    @Autowired
    private DeviseRepository deviseRepository;

    @Autowired
    private PMRepository personnemRepository;
    @Autowired
    private SwitchRepository switchRepository;
    @Autowired
    private InsFinRepository insFinRepository;

    @Autowired
    private PPRepository personnepRepository;

    @Autowired
    private ModeOuvCompteRepository modeOuvCRepository;

    @Autowired
    private ModeCloCompteRepository modeCloCRepo;

    @Autowired
    private ModeOuvCloCompteRepository modeOuvCloCompteRepository;

    @Autowired
    private ModeCloCompteRepository modeCloCompteRepository;

    @Autowired
    private StatutWalletRepository statutWalletRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private CaisseService caisseService;
    @Autowired
    @Lazy

    WalletServiceImpl walletServiceImpl;

    private String entityName = "compte";
    @Autowired
    private CompteIndicCompteYRepository compteIndicCompteYRepository;

@Override
public String getNumClientCommunWalletRib() {
        return this.numClientCommunWalletRib;
    }
    @Override
    @Transactional
    public CompteEntity create(CompteEntity entity) throws Exception {
        log.info("=== create Compte START ===");

        // Generate and assign RIB if not already set
        if (entity.getCompteRib() == null || entity.getCompteRib().isBlank()) {
            // Get codeAgence from the transient field
            String codeAgence = entity.getCodeAgence();

            if (codeAgence == null || codeAgence.isBlank()) {
                log.error("codeAgence is required for RIB generation but was null");
                throw new Exception("codeAgence is required for RIB generation");
            }

            String rib = genererRib(codeAgence);
            entity.setCompteRib(rib);
            log.info("Auto-generated RIB: {}", rib);
        }

        CompteEntity saved = compteRepository.save(entity);
        log.info("=== create Compte END - Compte ID: {} ===", saved.getCompteId());

        return saved;
    }

    @Override
    public CompteEntity update(Long id, CompteEntity entity) throws Exception {
        if (!compteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);

        // if
        // ((!CompteRepository.findById(id).get().getIdCompte().equals(entity.getCode()))
        // &&
        // !CompteRepository.findById(entity.getIdCompte(),
        // entity.getTypePartenaire()).isEmpty() )
        // throw new Exception("The Code " +entity.getIdCompte()+" is already used for
        // "+ entityName);

        entity.setCompteId(id);
        List<ModeCloCompteEntity> modeClo = modeCloCRepo
                .findByModeCloCompteCode(entity.getModeCloCompte().getModeCloCompteCode());
        entity.setModeCloCompte(modeClo.get(0));

        // List <CompteEntity> listComptes= entity.getModeCloCompte().getComptey();
        // if (listComptes==null)
        // listComptes=new ArrayList<>();
        // listComptes.add(entity);

        return compteRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!compteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        compteRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public CompteEntity getOne(Long id) throws Exception {
        if (!compteRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return compteRepository.findById(id).get();
    }

    @Override
    public List<CompteEntity> getAll() {

        List<CompteEntity> listCompte = new ArrayList<CompteEntity>();
        //log.info("ListCompte:"+listCompte);
        compteRepository.findAll().forEach(listCompte::add);
        return listCompte;
    }

    // @Override
    // public List<CompteEntity> findByNomCompte(String nom) {
    // return CompteRepository.findByNom(nom);
    // }

    @Override
    public Page<CompteEntity> getAll(Pageable pageable) {
        Page<CompteEntity> personneCompteage = compteRepository.findAll(pageable);
        //log.info("ListCompte:"+personneCompteage);
        return new PageImpl<>(personneCompteage.getContent(), pageable, personneCompteage.getTotalElements());

    }
    @Autowired
    NiveauCompteIndicCompteRepository  niveauCompteIndicCompteRepository ;

    @Autowired
    CompteIndicCompteYRepository  compteIndicCompteRepository ;

    @Autowired
    IndicCompteRepository indicCompteRepository;

    @Transactional
    @Override
    public void initIndicateursCompte(CompteEntity cpt){
        List <NiveauCompteIndicCompteEntity> indicateurs=null;
        CompteIndicCompteYEntity cptIndicCpt=null;
        CompteEntity cpt2=compteRepository.getById(cpt.getCompteId());
        IndicCompteEntity indicateur=null;
        WalletEntity wallet = walletRepository.findFirstByCompte(cpt2);
       if (cpt != null ){
            indicateurs=niveauCompteIndicCompteRepository.findByNiveauCompte(cpt.getNiveauCompte());
            for (int k = 0; k < indicateurs.size(); k++) {

                cptIndicCpt = new CompteIndicCompteYEntity ();
                cptIndicCpt.setCompteIndicCompteValeur(BigDecimal.valueOf(0L));
                cptIndicCpt.setCompteIndicCompteDate(LocalDate.now());
                compteIndicCompteRepository.save(cptIndicCpt);

                //cptIndicCpt.setWallet(cpt2.getWallet());
                cptIndicCpt.setWallet(wallet);
                indicateur = indicCompteRepository .getById (indicateurs.get(k).getIndicCompte().getIndicCompteId());
                cptIndicCpt.setIndicCompte(indicateur);                    
   
            }
    }
}
    @Transactional(rollbackFor = SQLException.class)
    @Override
    public CompteEntity addFereignKCompte(Long statutCompteId, Long deviseId, Long niveauCompteId,
                                          Long personneId, String typePersonne, Long modeOuvCompteId,
                                          Long personneIdMand, Long compteId,
                                          DemNewCompteEntity demande,
                                          String walletNoTelGestion, String walletEmailGestion,
                                          String walletNoTelSecours, String walletEmailSecours) throws Exception {

        StatutCompteEntity statutCompte = null;
        DeviseEntity devise;
        NiveauCompteEntity niveauCompte;
        CompteEntity compte = null;
        PPEntity personnep = null;
        PPEntity personnepMand = null;
        PMEntity personnem = null;
        ModeOuvCompteEntity modeOuvCp;
        // ModeCloCompteEntity modeCloCp;

        try {
            if (!statutCompteRepository.findById(statutCompteId).isPresent())
                throw new Exception("Unable to find  statutCompte with id " + statutCompteId);

            if (!deviseRepository.findById(deviseId).isPresent())
                throw new Exception("Unable to find devise with id " + deviseId);

            if (!niveauCompteRepository.findById(niveauCompteId).isPresent())
                throw new Exception("Unable to find type piece with id " + niveauCompteId);

            if (!compteRepository.findById(compteId).isPresent())
                throw new Exception("Unable to find compte with id " + compteId);

            if (typePersonne.equals("P")) {
                if (!personnepRepository.findById(personneId).isPresent())
                    throw new Exception("Unable to find personne physique with id " + personneId);

            }
            if (typePersonne.equals("M")) {
                if (!personnemRepository.findById(personneId).isPresent())
                    throw new Exception("Unable to find personne morale  with id " + personneId);
            }

            if (!modeOuvCRepository.findById(modeOuvCompteId).isPresent())
                throw new Exception("Unable to find mode ouv Compte with id " + modeOuvCompteId);

            // if (!modeCloCRepository.findById(modeCloCompteId).isPresent())
            // throw new Exception("Unable to find mode cloture Compte with id " +
            // modeCloCompteId);

            statutCompte = statutCompteRepository.getById(statutCompteId);
            modeOuvCp = modeOuvCRepository.getById(modeOuvCompteId);
            // modeCloCp = modeCloCRepository.getById(modeCloCompteId);
            devise = deviseRepository.getById(deviseId);
            niveauCompte = niveauCompteRepository.getById(niveauCompteId);
            compte = compteRepository.getById(compteId);

            // if (typePersonne.equals("P")) {
            //     personnep = personnepRepository.getById(personneId);
            //     compte.setPersonnePTitu(personnep);
            // }
            // if (typePersonne.equals("M")) {
            //     personnem = personnemRepository.getById(personneId);
            //     compte.setPersonneMTitu(personnem);
            // }

            //    personnepMand = personnepRepository.getById(personneIdMand);
            //     compte.setPersonnePMand(personnepMand);

            compte.setStatutCompte(statutCompte);
            compte.setDevise(devise);
            compte.setNiveauCompte(niveauCompte);
            compte.setModeOuvCompte(modeOuvCp);
            if (walletNoTelGestion != null && !walletNoTelGestion.isEmpty()) {

                String numClientPart = compte.getCompteRib().substring(5, 17);
                String walletNo = genererWalletNo(demande, numClientPart);

                // 3. Create and link wallet
                WalletEntity wallet = WalletEntity.builder()
                        .walletCreationDate(LocalDate.now())
                        .walletNo(walletNo)
                        .walletNoTelGestion(walletNoTelGestion)
                        .walletEmailGestion(walletEmailGestion)
                        .walletGesNoTelSecours(walletNoTelSecours)
                        .walletEmailSecours(walletEmailSecours)
                        .build();
                wallet = walletServiceImpl.create(wallet);
                wallet = walletServiceImpl.addFereignKWallet(compte.getCompteId(), wallet.getWalletId());
            }
            return compte;

            // if (modeCloCp!= null)
            // compte.setModeCloCompte(modeCloCp);
            // CompteRepository.save(Compte);
        } catch (SQLException sqlException) {

            log.info(sqlException.getMessage());
        }

        return compte;

    }

//    @Transactional(rollbackFor = SQLException.class)
//    @Override
//
//    public CompteEntity addFereignKCompte(  Long statutCompteId, Long deviseId,
//                                            Long niveauCompteId, Long personneId,
//                                            String typePersonne,
//                                            Long modeOuvCompteId,
//                                            Long personneIdMand,
//                                            Long compteId) throws Exception {
//
//        StatutCompteEntity statutCompte = null;
//        DeviseEntity devise;
//        NiveauCompteEntity niveauCompte;
//        CompteEntity compte = null;
//        PPEntity personnep = null;
//        PPEntity personnepMand = null;
//        PMEntity personnem = null;
//        ModeOuvCompteEntity modeOuvCp;
//        // ModeCloCompteEntity modeCloCp;
//
//        try {
//            if (!statutCompteRepository.findById(statutCompteId).isPresent())
//                throw new Exception("Unable to find  statutCompte with id " + statutCompteId);
//
//            if (!deviseRepository.findById(deviseId).isPresent())
//                throw new Exception("Unable to find devise with id " + deviseId);
//
//            if (!niveauCompteRepository.findById(niveauCompteId).isPresent())
//                throw new Exception("Unable to find type piece with id " + niveauCompteId);
//
//            if (!compteRepository.findById(compteId).isPresent())
//                throw new Exception("Unable to find compte with id " + compteId);
//
//            if (typePersonne.equals("P")) {
//                if (!personnepRepository.findById(personneId).isPresent())
//                    throw new Exception("Unable to find personne physique with id " + personneId);
//
//            }
//            if (typePersonne.equals("M")) {
//                if (!personnemRepository.findById(personneId).isPresent())
//                    throw new Exception("Unable to find personne morale  with id " + personneId);
//            }
//
//            if (!modeOuvCRepository.findById(modeOuvCompteId).isPresent())
//                throw new Exception("Unable to find mode ouv Compte with id " + modeOuvCompteId);
//
//            // if (!modeCloCRepository.findById(modeCloCompteId).isPresent())
//            // throw new Exception("Unable to find mode cloture Compte with id " +
//            // modeCloCompteId);
//
//            statutCompte = statutCompteRepository.getById(statutCompteId);
//            modeOuvCp = modeOuvCRepository.getById(modeOuvCompteId);
//            // modeCloCp = modeCloCRepository.getById(modeCloCompteId);
//            devise = deviseRepository.getById(deviseId);
//            niveauCompte = niveauCompteRepository.getById(niveauCompteId);
//            compte = compteRepository.getById(compteId);
//
//            // if (typePersonne.equals("P")) {
//            //     personnep = personnepRepository.getById(personneId);
//            //     compte.setPersonnePTitu(personnep);
//            // }
//            // if (typePersonne.equals("M")) {
//            //     personnem = personnemRepository.getById(personneId);
//            //     compte.setPersonneMTitu(personnem);
//            // }
//
//            //    personnepMand = personnepRepository.getById(personneIdMand);
//            //     compte.setPersonnePMand(personnepMand);
//
//            compte.setStatutCompte(statutCompte);
//            compte.setDevise(devise);
//            compte.setNiveauCompte(niveauCompte);
//            compte.setModeOuvCompte(modeOuvCp);
//
//
//            // if (modeCloCp!= null)
//            // compte.setModeCloCompte(modeCloCp);
//            // CompteRepository.save(Compte);
//        } catch (SQLException sqlException) {
//
//           log.info(sqlException.getMessage());
//        }
//
//        return compte;
//
//    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        compteRepository.deleteCompteByIds(Arrays.asList(ids));
        return true;

    }


    @Override
    public Optional<CompteEntity> findFirstByWallet (WalletEntity wallet) {

        CompteEntity compte=wallet.getCompte();

        
       return Optional.of(compte);    
   }


   @Autowired
   private DocInYRepository docInYRepo;
    public ResponseEntity<CompteEntity> findFirstByPersonneM(String codePieceidentite, String numPiece) throws MimException {

        
         PMEntity pm=personnemRepository.findByPmNoPieceIdentite(numPiece);

         if ( pm == null ){            
                log.info("Personne non Trouvée");          
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PERSONNE_NON_TROUVEE);
        }         
         DocInYEntity docInY=  docInYRepo.findFirstByPersonnemTituAndComptey_StatutCompte_StatutCompteCodeNot(pm, "FERME");
         CompteEntity compte=docInY.getComptey();         
         
        return ResponseEntity.status(HttpStatus.OK).body(compte);    
    }

    public ResponseEntity<CompteEntity> findFirstByPersonneP(String codePieceidentite, String numPiece) throws MimException {



        PPEntity pp=personnepRepository.findByPpNoPieceIdentite(numPiece);

        if ( pp == null ){
            log.info("Personne non Trouvée");          
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PERSONNE_NON_TROUVEE);        }

        DocInYEntity docInY=  docInYRepo.findFirstByPersonnepTituAndComptey_StatutCompte_StatutCompteCodeNot(pp, "FERME");
        if (docInY==null)
            return ResponseEntity.status(HttpStatus.OK).body(null);

        CompteEntity compte=docInY.getComptey();
        
       // CompteEntity compte=compteRepository.findFirstByPersonnePTitu(personneP);

        
       return ResponseEntity.status(HttpStatus.OK).body(compte);
        

   }



   public ResponseEntity<CompteEntity> findFirstByPersonnePMand(String codePieceidentite, String numPiece) {



    PPEntity pp=personnepRepository.findByPpNoPieceIdentite(numPiece);

    DocInYEntity docInY=  docInYRepo.findFirstByPersonnepMandAndComptey_StatutCompte_StatutCompteCodeNot(pp, "FERME");
    if (docInY==null)
        return ResponseEntity.status(HttpStatus.OK).body(null);

    CompteEntity compte=docInY.getComptey();
    
   // CompteEntity compte=compteRepository.findFirstByPersonnePTitu(personneP);

    
   return ResponseEntity.status(HttpStatus.OK).body(compte);
    

}

   String walletNoInterne="000001";
   String cle;
   String numClientCommunWalletRib="000001";
   String fixeWallet="";//"400";
   String numClientRib;
   String codeBank="55"; ///to get from millime exploitant code

   void genererNumeroClient(String niv) {

    long comptesCount=compteRepository.count();
    String seq =   StringUtils.leftPad(("" + (Long.parseLong(walletNoInterne) + comptesCount)),8, '0');


   // this.cle = StringUtils.leftPad(""+(Long.parseLong(seq) % 13),2,'0');
    // this.cle = ""+(Long.parseLong(seq) % 9);

    String seq2= niv + seq +"00";
    this.cle = ""+(Long.parseLong(seq2) % 9);

    log.info(seq2);
    this.numClientCommunWalletRib = this.fixeWallet + niv + seq2 +"00"+ this.cle;
  }

 // [InsFinCode 2 digits][AgenceCode 3 digits][0][9 random digits][00][key mod 9][RIBkey mod 97]
 //@param codeAgence The agency code (3 digits) from the demande
     //* @return Generated RIB (20 digits)

    @Transactional
    public String genererRib(String codeAgence) {
        log.info("=== genererRib START ===");
        log.info("Code Agence received: {}", codeAgence);

        // 1. Get InsFinCode from entity where insFinBoolMillimePay = true
        InsFinEntity insFinMillime = insFinRepository.findFirstByInsFinBoolMillimePayTrue();
        if (insFinMillime == null || insFinMillime.getInsFinCode() == null) {
            log.error("InsFin with insFinBoolMillimePay=true not found");
            throw new RuntimeException("InsFin with insFinBoolMillimePay=true not found");
        }

        String codeBank = insFinMillime.getInsFinCode();
        log.info("InsFin Code from DB: {}", codeBank);

        // Remove leading zero if code is 3+ digits, then ensure exactly 2 digits
        if (codeBank.length() >= 3) {
            codeBank = codeBank.replaceFirst("^0", "");
        }
        codeBank = StringUtils.leftPad(codeBank, 2, '0');
        if (codeBank.length() > 2) {
            codeBank = codeBank.substring(0, 2);
        }
        log.info("Code Bank (2 digits): {}", codeBank);

        // 2. Ensure codeAgence is exactly 3 digits
        if (codeAgence == null || codeAgence.isBlank()) {
            log.error("Code Agence is null or empty");
            throw new RuntimeException("Code Agence is required for RIB generation");
        }
        codeAgence = codeAgence.trim();
        codeAgence = StringUtils.leftPad(codeAgence, 3, '0');
        if (codeAgence.length() > 3) {
            codeAgence = codeAgence.substring(0, 3);
        }
        log.info("Code Agence (3 digits): {}", codeAgence);

        // 3. Generate 9 random digits for client number
        Random random = new Random();
        StringBuilder clientNumber = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            clientNumber.append(random.nextInt(10));
        }
        log.info("Client Number (9 random digits): {}", clientNumber);

        // 4. Build the part for modulo 9 calculation: "0" + clientNumber + "00"
        String partForMod9 = "0" + clientNumber.toString() + "00";
        log.info("Part for mod 9 calculation: {}", partForMod9);

        BigInteger partForMod9Big = new BigInteger(partForMod9);
        BigInteger nine = BigInteger.valueOf(9);
        String cle = partForMod9Big.mod(nine).toString();
        log.info("Key (mod 9): {}", cle);

        // 5. Build the number before RIB key
        // Structure: [codeBank 2][codeAgence 3][0][clientNumber 9][00][cle 1] = 17 digits
        String beforeRibKey = codeBank + codeAgence + "0" + clientNumber.toString() + "00" + cle;
        log.info("Before RIB Key (17 digits): {}", beforeRibKey);

        // 6. Calculate RIB key (mod 97)
        BigInteger bigCompteGenere = new BigInteger(beforeRibKey + "00");
        BigInteger ninetySeven = new BigInteger("97");
        BigInteger bigCheck = ninetySeven.subtract(bigCompteGenere.mod(ninetySeven));
        String ribKey = StringUtils.leftPad(bigCheck.toString(), 2, "0");
        log.info("RIB Key (mod 97): {}", ribKey);

        // 7. Final RIB (20 digits)
        String rib = beforeRibKey + ribKey;
        log.info("=== Generated RIB: {} ===", rib);

        // Store for wallet generation (same format as before)
        this.numClientCommunWalletRib = "0" + clientNumber.toString() + "00" + cle;
        log.info("numClientCommunWalletRib for wallet: {}", this.numClientCommunWalletRib);

        return rib;
    }
///////////////////////////


// xInsFinCode = String(this.codeBank)
String WalletType = "01";
String yWalletCodeSwitch = "1";
String yZero = "0";


//public String  genererWalletNo() {
//    //                             1            1                  2                2                               12 ====  18
//    var num = this.yWalletCodeSwitch + this.yZero + this.codeBank + this.WalletType + this.numClientCommunWalletRib;
//    var walletKey = Tools.luhnKey(num);
//    return num + walletKey;
//  }
@Transactional
@Override
public String genererWalletNo(DemNewCompteEntity demande, String numClientCommunWalletRib) {
    log.info("=== genererWalletNo START ===");
    InsFinEntity insFinMillime = insFinRepository.findFirstByInsFinBoolMillimePayTrue();
    String codeBank = insFinMillime.getInsFinCode();

    // 1. Get the wallet code switch (yWalletCodeSwitch) from xSwitchPai where switchPaiBoolMobile = true
    SwitchEntity mobileSwitch = switchRepository.findFirstBySwitchPaiBoolMobileTrue();
    if (mobileSwitch == null) {
        log.error("No mobile switch found with switchPaiBoolMobile = true");
        throw new RuntimeException("Mobile switch not configured");
    }

    String yWalletCodeSwitch = mobileSwitch.getSwitchPaiCode(); // e.g., "1"
    log.info("Wallet code switch from DB: {}", yWalletCodeSwitch);

    // 2. Fixed zero (always "0")
    String yZero = "0";

    // 3. codeBank is already provided from RIB generation
    log.info("Code Bank: {}", codeBank);

    // 4. Determine WalletType based on demande conditions
    String WalletType = determineWalletType(demande);
    log.info("Wallet Type: {}", WalletType);
    //Cpde agence

    // 5. numClientCommunWalletRib is the same as generated in RIB
    log.info("numClientCommunWalletRib: {}", numClientCommunWalletRib);

    // 6. Build the wallet number without check digit
    // Format: [yWalletCodeSwitch][yZero][codeBank][WalletType][numClientCommunWalletRib]
    String num = yWalletCodeSwitch + yZero + codeBank + WalletType + numClientCommunWalletRib;
    log.info("Wallet number before Luhn key: {}", num);

    // 7. Calculate Luhn key
    var walletKey = Tools.luhnKey(num);
    log.info("Luhn key: {}", walletKey);

    // 8. Return complete wallet number
    String walletNo = num + walletKey;
    log.info("Generated wallet number: {}", walletNo);

    return walletNo;
}

    /**
     * Determine wallet type based on demande conditions
     * @param demande The demande entity
     * @return Wallet type code ("01" or "02")
     */
    private String determineWalletType(DemNewCompteEntity demande) {
        String modeOuvCode = demande.getModeOuvCompte() != null ?
                demande.getModeOuvCompte().getModeOuvCompteCode() : null;

        // Check for commercial wallet (type "02")
        // Condition: tituPmMatriculeFiscal exists AND niveauCompteId == 6
        boolean isCommercialWallet = (demande.getTituPmMatriculeFiscal() != null &&
                !demande.getTituPmMatriculeFiscal().isBlank()) &&
                demande.getNiveauCompte() != null &&
                demande.getNiveauCompte().getNiveauCompteId() == 6L;

        if (isCommercialWallet) {
            return "02"; // Commercial wallet
        }

        // Default wallet type for mobile/agence opening modes
        if ("3".equals(modeOuvCode) || "4".equals(modeOuvCode)) {
            return "01"; // Standard wallet
        }

        // Default fallback
        return "01";
    }

    /**
     * Get the current balance for a compte by reading the SOLDE_CLI indicator
     */
    public BigDecimal getSoldeByIndicateur(CompteEntity compte) throws MimException {
        if (compte == null) {
            throw new MimException("BUSINESS", "COMPTE_NULL");
        }

        // Get the wallet associated with this compte
        WalletEntity wallet = compte.getWallets() != null && !compte.getWallets().isEmpty()
                ? compte.getWallets().get(0)
                : null;

        if (wallet == null) {
            throw new MimException("BUSINESS", "WALLET_NOT_FOUND_FOR_COMPTE");
        }

        // Find the SOLDE_CLI indicator value for this wallet
        IndicCompteEntity soldeIndicator = indicCompteRepository
                .findByIndicCompteCode(Constantes.MillimeIndicators.SOLDE_CLI)
                .orElseThrow(() -> new MimException("BUSINESS", "INDICATOR_SOLDE_CLI_NOT_FOUND"));

        CompteIndicCompteYEntity soldeEntry = compteIndicCompteYRepository
                .findByWalletAndIndicCompte(wallet, soldeIndicator)
                .orElse(null);

        return soldeEntry != null ? soldeEntry.getCompteIndicCompteValeur() : BigDecimal.ZERO;
    }
    /**
      * Get the limit value for an indicator based on the compte's niveau
            * This retrieves the threshold from x_niveau_indic_auto table
     */
    @Override
    public BigDecimal getLimitForIndicator(CompteEntity compte, String indicatorCode) throws MimException {
        if (compte == null) {
            throw new MimException("BUSINESS", "COMPTE_NULL");
        }

        if (compte.getNiveauCompte() == null) {
            throw new MimException("BUSINESS", "NIVEAU_COMPTE_NOT_SET");
        }

        IndicCompteEntity indicator = indicCompteRepository
                .findByIndicCompteCode(indicatorCode)
                .orElseThrow(() -> new MimException("BUSINESS", "INDICATOR_NOT_FOUND: " + indicatorCode));

        NiveauCompteIndicCompteEntity niveauIndicator = niveauCompteIndicCompteRepository
                .findByNiveauCompteAndIndicCompte(compte.getNiveauCompte(), indicator)
                .orElseThrow(() -> new MimException("BUSINESS",
                        "LIMIT_NOT_CONFIGURED_FOR_NIVEAU_AND_INDICATOR: " +
                                compte.getNiveauCompte().getNiveauCompteCode() + " - " + indicatorCode));

        return niveauIndicator.getNiveauIndicAutoValeur();
    }

    @Override
  @Transactional
  public BigDecimal setSoldeByIndicateur(CompteEntity cp,BigDecimal solde)
  {
    //cptIndicCpt.setWallet(cpt2.getWallet());
    WalletEntity wallet = walletRepository.findFirstByCompte(cp);
    CompteIndicCompteYEntity ind=compteIndicCompteRepository.findFirstByWalletAndIndicCompte_IndicCompteCode(wallet,Constantes.MillimeIndicators.SOLDE_CLI);
    ind.setCompteIndicCompteValeur(solde  );
    return ind.getCompteIndicCompteValeur();
  }


//   @Override
//   @Transactional
//   public float setValeurIndicateur(CompteEntity cp,String indicateur,Float valeur)
//   {
//     CompteIndicCompteYEntity ind=compteIndicCompteRepository.findFirstByWalletAndIndicCompte_IndicCompteCode(cp.getWallet(),indicateur);

//     ind.setCompteIndicCompteValeur( BigDecimal.valueOf(valeur)  );
//     return ind.getCompteIndicCompteValeur().floatValue();
//   }


  @Override
  @Transactional
  public BigDecimal setValeurIndicateur(CompteEntity cp,String indicateur,BigDecimal valeur)
  {
    WalletEntity wallet = walletRepository.findFirstByCompte(cp);
    CompteIndicCompteYEntity ind=compteIndicCompteRepository.findFirstByWalletAndIndicCompte_IndicCompteCode(wallet,indicateur);

    ind.setCompteIndicCompteValeur( valeur );
    return ind.getCompteIndicCompteValeur();
  }

  @Override
  @Transactional
  public BigDecimal getValeurIndicateur(CompteEntity cp,String indicateur)
  {
    WalletEntity wallet = walletRepository.findFirstByCompte(cp);
    CompteIndicCompteYEntity ind=compteIndicCompteRepository.findFirstByWalletAndIndicCompte_IndicCompteCode(wallet,indicateur);
    return ind.getCompteIndicCompteValeur();
  }

//  @Override
//  @Transactional
//  public BigDecimal ajouterValeurAIndicateur(CompteEntity cp,String indicateur, BigDecimal valeur) throws MimException
//  {
//    WalletEntity wallet = walletRepository.findFirstByCompte(cp);
//    CompteIndicCompteYEntity ind=compteIndicCompteRepository.findFirstByWalletAndIndicCompte_IndicCompteCode(wallet,indicateur);
//    NiveauCompteIndicCompteEntity niveauCompteIndicCompte = niveauCompteIndicCompteRepository.findFirstByNiveauCompteAndIndicCompte_IndicCompteCode(cp.getNiveauCompte(),
//                                                                                                                                                    indicateur);
//    if (wallet==null || ind==null || niveauCompteIndicCompte==null || valeur==null)
//        throw new MimException("BUSINESS",16," ");
//
//    if (  niveauCompteIndicCompte.getNiveauIndicAutoValeur().compareTo(ind.getCompteIndicCompteValeur().add(valeur)) == -1 )
//        throw new MimException("BUSINESS",1);
//    else{
//        BigDecimal valeur2= ind.getCompteIndicCompteValeur().add(valeur);
//
//        if (valeur2.compareTo(BigDecimal.valueOf(0L) ) ==-1 )
//            throw new MimException("BUSINESS",3);
//
//
//        ind.setCompteIndicCompteValeur(valeur2);
//    }
//    return ind.getCompteIndicCompteValeur();
//  }


/**
 * Add value to an indicator for a compte
 * This updates the y_compte_indic_util table
 */
@Override
@Transactional
public void ajouterValeurAIndicateur(CompteEntity compte, String indicatorCode, BigDecimal amount)
        throws MimException {

    log.info("=== ajouterValeurAIndicateur START ===");
    log.info("Account: {}", compte != null ? compte.getCompteId() : "null");
    log.info("Indicator: {}", indicatorCode);
    log.info("Amount to add (millimes): {}", amount);

    if (compte == null) {
        log.error("Compte is null!");
        throw new MimException("BUSINESS", "COMPTE_NULL");
    }

    // Get the wallet associated with this compte
    WalletEntity wallet = compte.getWallets() != null && !compte.getWallets().isEmpty()
            ? compte.getWallets().get(0)
            : null;

    if (wallet == null) {
        wallet = walletRepository.findFirstByCompte(compte);
    }

    if (wallet == null) {
        log.error("Wallet not found for compte: {}", compte.getCompteId());
        throw new MimException("BUSINESS", "WALLET_NOT_FOUND_FOR_COMPTE");
    }

    log.info("Wallet found: {}", wallet.getWalletNo());

    IndicCompteEntity indicator = indicCompteRepository
            .findByIndicCompteCode(indicatorCode)
            .orElseThrow(() -> {
                log.error("Indicator not found: {}", indicatorCode);
                return new MimException("BUSINESS", "INDICATOR_NOT_FOUND: " + indicatorCode);
            });

    // Find or create the indicator entry
    CompteIndicCompteYEntity indicatorEntry = compteIndicCompteYRepository
            .findByWalletAndIndicCompte(wallet, indicator)
            .orElse(CompteIndicCompteYEntity.builder()
                    .wallet(wallet)
                    .indicCompte(indicator)
                    .compteIndicCompteValeur(BigDecimal.ZERO)
                    .compteIndicCompteDate(java.time.LocalDate.now())
                    .build());

    // Log current value before update
    BigDecimal currentValue = indicatorEntry.getCompteIndicCompteValeur();
    log.info("Current indicator value: {}", currentValue);

    // Update the value
    BigDecimal newValue = currentValue.add(amount);
    log.info("New indicator value will be: {}", newValue);

    indicatorEntry.setCompteIndicCompteValeur(newValue);

    compteIndicCompteYRepository.save(indicatorEntry);

    log.info("=== ajouterValeurAIndicateur END ===");

    // ============================================================================
    // AUTO-UPDATE SORTIE_CLI WHEN SORTIE_CASHOUT OR SORTIE_TRANSFER CHANGES
    // ============================================================================
    if (indicatorCode.equals(Constantes.MillimeIndicators.SORTIE_CASHOUT) ||
            indicatorCode.equals(Constantes.MillimeIndicators.SORTIE_TRANSFER)) {

        log.info("Auto-updating SORTIE_CLI for changes in {}", indicatorCode);

        // Recalculate SORTIE_CLI as the sum of SORTIE_CASHOUT + SORTIE_TRANSFER
        BigDecimal cashoutValue = getIndicatorValue(compte, Constantes.MillimeIndicators.SORTIE_CASHOUT);
        BigDecimal transferValue = getIndicatorValue(compte, Constantes.MillimeIndicators.SORTIE_TRANSFER);
        BigDecimal totalSortie = cashoutValue.add(transferValue);

        log.info("SORTIE_CASHOUT: {}, SORTIE_TRANSFER: {}, Total SORTIE_CLI: {}",
                cashoutValue, transferValue, totalSortie);

        // Update SORTIE_CLI with the calculated total
        IndicCompteEntity sortieCliIndicator = indicCompteRepository
                .findByIndicCompteCode(Constantes.MillimeIndicators.SORTIE_CLI)
                .orElse(null);

        if (sortieCliIndicator != null) {
            CompteIndicCompteYEntity sortieCliEntry = compteIndicCompteYRepository
                    .findByWalletAndIndicCompte(wallet, sortieCliIndicator)
                    .orElse(CompteIndicCompteYEntity.builder()
                            .wallet(wallet)
                            .indicCompte(sortieCliIndicator)
                            .compteIndicCompteValeur(BigDecimal.ZERO)
                            .compteIndicCompteDate(java.time.LocalDate.now())
                            .build());

            sortieCliEntry.setCompteIndicCompteValeur(totalSortie);
            compteIndicCompteYRepository.save(sortieCliEntry);

            log.info("Updated SORTIE_CLI to: {}", totalSortie);
        }
    }
}
    /**
     * Get the calculated SORTIE_CLI value (sum of SORTIE_CASHOUT + SORTIE_TRANSFER)
     */
    @Override
    public BigDecimal getSortieCli(CompteEntity compte) throws MimException {
        BigDecimal cashout = getIndicatorValue(compte, Constantes.MillimeIndicators.SORTIE_CASHOUT);
        BigDecimal transfer = getIndicatorValue(compte, Constantes.MillimeIndicators.SORTIE_TRANSFER);
        return cashout.add(transfer);
    }
//   @Override
//   @Transactional
//   public BigDecimal ajouterValeurAIndicateur(CompteEntity cp,String indicateur, BigDecimal valeur, RoleEntity role) throws MimException
//   {
//      BigDecimal bigDecimalValeur = ajouterValeurAIndicateur( cp, indicateur,  valeur );


//     return bigDecimalValeur;
//   }

//  @Override
//  @Transactional
//  public BigDecimal checkAjouterValeurAIndicateur(CompteEntity cp,String indicateur, BigDecimal valeur) throws MimException
//  {
//    WalletEntity wallet = walletRepository.findFirstByCompte(cp);
//    CompteIndicCompteYEntity ind=compteIndicCompteRepository.findFirstByWalletAndIndicCompte_IndicCompteCode(wallet,indicateur);
//
//    NiveauCompteIndicCompteEntity niveauCompteIndicCompte = niveauCompteIndicCompteRepository.findFirstByNiveauCompteAndIndicCompte_IndicCompteCode(cp.getNiveauCompte(),
//                                                                                                                                                 indicateur);
//    BigDecimal valeur2=null;
//    if (  niveauCompteIndicCompte.getNiveauIndicAutoValeur().compareTo(ind.getCompteIndicCompteValeur().add(valeur)) == -1 )
//
//        throw new MimException("BUSINESS",33, niveauCompteIndicCompte.getIndicCompte().getIndicCompteInfoLibre());
//
//        //throw new InternalErrorException (niveauCompteIndicCompte.getIndicCompte().getIndicCompteInfoLibre()+" non respecté");
//    else{
//         valeur2= ind.getCompteIndicCompteValeur().add(valeur);
//
//         if (valeur2.compareTo(BigDecimal.valueOf(0L) ) ==-1 )
//            throw new MimException("BUSINESS",3, niveauCompteIndicCompte.getIndicCompte().getIndicCompteInfoLibre());
//    }
//    return valeur2;
//  }
    /**
     * Get the current value of an indicator for a compte
     */
    public BigDecimal getIndicatorValue(CompteEntity compte, String indicatorCode) throws MimException {
        if (compte == null) {
            throw new MimException("BUSINESS", "COMPTE_NULL");
        }

        WalletEntity wallet = compte.getWallets() != null && !compte.getWallets().isEmpty()
                ? compte.getWallets().get(0)
                : null;

        if (wallet == null) {
            throw new MimException("BUSINESS", "WALLET_NOT_FOUND_FOR_COMPTE");
        }

        IndicCompteEntity indicator = indicCompteRepository
                .findByIndicCompteCode(indicatorCode)
                .orElseThrow(() -> new MimException("BUSINESS", "INDICATOR_NOT_FOUND: " + indicatorCode));

        CompteIndicCompteYEntity indicatorEntry = compteIndicCompteYRepository
                .findByWalletAndIndicCompte(wallet, indicator)
                .orElse(null);

        return indicatorEntry != null ? indicatorEntry.getCompteIndicCompteValeur() : BigDecimal.ZERO;
    }
    /**
     * Check if adding an amount would exceed the indicator limit
     * This compares actual value + amount against the niveau limit
     */
    public void checkIndicatorLimit(CompteEntity compte, String indicatorCode, BigDecimal amountToAdd)
            throws MimException {

        log.info("=== checkIndicatorLimit START ===");
        log.info("Account: {}", compte != null ? compte.getCompteId() : "null");
        log.info("Indicator: {}", indicatorCode);
        log.info("Amount to check (millimes): {}", amountToAdd);

        BigDecimal currentValue = getIndicatorValue(compte, indicatorCode);
        log.info("Current indicator value: {}", currentValue);

        BigDecimal limit = getLimitForIndicator(compte, indicatorCode);
        log.info("Limit for indicator: {}", limit);

        BigDecimal newValue = currentValue.add(amountToAdd);
        log.info("New value would be: {}", newValue);

        if (newValue.compareTo(limit) > 0) {
            log.error("LIMIT_EXCEEDED for {}: current={}, adding={}, limit={}, new={}",
                    indicatorCode, currentValue, amountToAdd, limit, newValue);
            throw new MimException("BUSINESS",
                    String.format("LIMIT_EXCEEDED for %s: current=%s, adding=%s, limit=%s, new=%s",
                            indicatorCode, currentValue, amountToAdd, limit, newValue));
        }

        log.info("=== checkIndicatorLimit END - Limit OK ===");
    }
@Override
@Transactional
public BigDecimal checkAjouterValeurAIndicateur(CompteEntity cp, String indicateur, BigDecimal valeur) throws MimException {

    log.info("=== checkAjouterValeurAIndicateur START ===");
    log.info("Account: {}", cp != null ? cp.getCompteId() : "null");
    log.info("Indicator: {}", indicateur);
    log.info("Value to check (millimes): {}", valeur);

    WalletEntity wallet = walletRepository.findFirstByCompte(cp);
    CompteIndicCompteYEntity ind = compteIndicCompteRepository.findFirstByWalletAndIndicCompte_IndicCompteCode(wallet, indicateur);

    if (wallet == null || ind == null) {
        log.error("Wallet or indicator entry not found. Wallet: {}, Indicator entry: {}",
                wallet != null ? wallet.getWalletNo() : "null", ind != null ? "exists" : "null");
        throw new MimException("BUSINESS", 16, " ");
    }

    log.info("Current indicator value: {}", ind.getCompteIndicCompteValeur());

    // First, check if this is a detail indicator and get its master
    IndicCompteEntity indicator = ind.getIndicCompte();
    log.info("Indicator details: Code={}, Name={}, IsDetail={}",
            indicator.getIndicCompteCode(), indicator.getIndicCompteDsg(), indicator.isDetail());

    if (indicator.isDetail() && indicator.getMasterIndicator() != null) {
        log.info("This is a detail indicator. Master indicator: {}", indicator.getMasterIndicator().getIndicCompteCode());

        // Get the master indicator's limit
        IndicCompteEntity masterIndicator = indicator.getMasterIndicator();
        NiveauCompteIndicCompteEntity niveauCompteMasterIndic = niveauCompteIndicCompteRepository
                .findFirstByNiveauCompteAndIndicCompte_IndicCompteCode(cp.getNiveauCompte(), masterIndicator.getIndicCompteCode());

        if (niveauCompteMasterIndic != null) {
            BigDecimal masterLimit = niveauCompteMasterIndic.getNiveauIndicAutoValeur();
            BigDecimal currentMasterValue = BigDecimal.ZERO;

            // Get all detail indicators under this master and sum their values
            List<CompteIndicCompteYEntity> detailIndicators = compteIndicCompteRepository
                    .findByWalletAndIndicCompte_MasterIndicator(wallet, masterIndicator);

            log.info("Found {} detail indicators under master", detailIndicators.size());

            for (CompteIndicCompteYEntity detail : detailIndicators) {
                currentMasterValue = currentMasterValue.add(detail.getCompteIndicCompteValeur());
                log.info("Detail indicator {}: {}", detail.getIndicCompte().getIndicCompteCode(), detail.getCompteIndicCompteValeur());
            }

            // For the current detail, add the new value we're trying to add
            if (ind.getIndicCompte().getIndicCompteCode().equals(indicateur)) {
                currentMasterValue = currentMasterValue.add(valeur);
                log.info("After adding new value, master total would be: {}", currentMasterValue);
            }

            // Check against master limit
            log.info("Master limit: {}, Master total would be: {}", masterLimit, currentMasterValue);
            if (masterLimit.compareTo(currentMasterValue) < 0) {
                log.error("Master limit exceeded: {} < {}", masterLimit, currentMasterValue);
                throw new MimException("BUSINESS", 33, "Master limit exceeded: " + masterIndicator.getIndicCompteDsg());
            }
        } else {
            log.warn("No limit configured for master indicator: {}", masterIndicator.getIndicCompteCode());
        }
    }

    NiveauCompteIndicCompteEntity niveauCompteIndicCompte = niveauCompteIndicCompteRepository
            .findFirstByNiveauCompteAndIndicCompte_IndicCompteCode(cp.getNiveauCompte(), indicateur);

    if (niveauCompteIndicCompte == null) {
        log.error("No level-indicator configuration found for niveau: {} and indicator: {}",
                cp.getNiveauCompte() != null ? cp.getNiveauCompte().getNiveauCompteCode() : "null", indicateur);
        throw new MimException("BUSINESS", 16, "Indicator not found: " + indicateur);
    }

    BigDecimal valeur2 = null;
    BigDecimal currentValue = ind.getCompteIndicCompteValeur();
    BigDecimal limit = niveauCompteIndicCompte.getNiveauIndicAutoValeur();
    BigDecimal potentialNewValue = currentValue.add(valeur);

    log.info("Detail limit check - Current: {}, Adding: {}, Limit: {}, Would be: {}",
            currentValue, valeur, limit, potentialNewValue);

    if (limit.compareTo(potentialNewValue) < 0) {
        log.error("Detail limit exceeded: {} < {}", limit, potentialNewValue);
        throw new MimException("BUSINESS", 33, "Detail limit exceeded: " + indicator.getIndicCompteDsg());
    } else {
        valeur2 = potentialNewValue;

        if (valeur2.compareTo(BigDecimal.valueOf(0L)) < 0) {
            log.error("Negative value not allowed: {}", valeur2);
            throw new MimException("BUSINESS", 3, "Negative value not allowed");
        }
    }

    log.info("=== checkAjouterValeurAIndicateur END - Check passed ===");
    return valeur2;
}
    /**
     * Validate if a transaction would violate balance or outflow limits
     */
    @Override
    public void validateTransaction(CompteEntity compte, BigDecimal amount, String operationType)
            throws MimException {

        log.info("=== validateTransaction START ===");
        log.info("Account: {}", compte != null ? compte.getCompteId() : "null");
        log.info("Operation Type: {}", operationType);
        log.info("Amount (millimes): {}", amount);

        if (compte == null) {
            log.error("Compte is null!");
            throw new MimException("BUSINESS", "COMPTE_NULL");
        }

        log.info("Account niveau: {}", compte.getNiveauCompte() != null ? compte.getNiveauCompte().getNiveauCompteCode() : "null");

        // For CASHIN: check if new balance would exceed SOLDE_MAX
        if ("CASHIN".equals(operationType)) {
            BigDecimal currentBalance = getSoldeByIndicateur(compte);
            BigDecimal balanceLimit = getLimitForIndicator(compte, Constantes.MillimeIndicators.SOLDE_MAX);
            BigDecimal newBalance = currentBalance.add(amount);

            log.info("CASHIN validation:");
            log.info("  Current balance: {}", currentBalance);
            log.info("  Balance limit (SOLDE_MAX): {}", balanceLimit);
            log.info("  Amount to add: {}", amount);
            log.info("  New balance would be: {}", newBalance);

            if (newBalance.compareTo(balanceLimit) > 0) {
                log.error("SOLDE_MAX_EXCEEDED: current={}, adding={}, max={}, new={}",
                        currentBalance, amount, balanceLimit, newBalance);
                throw new MimException("BUSINESS", 33);
            }
        }

        // For CASHOUT: check if new TOTAL outflow (SORTIE_CLI) would exceed SORTIE_MAX
        if ("CASHOUT".equals(operationType)) {
            log.info("CASHOUT validation:");

            // Get BOTH current values
            BigDecimal currentCashout = getIndicatorValue(compte, Constantes.MillimeIndicators.SORTIE_CASHOUT);
            BigDecimal currentTransfer = getIndicatorValue(compte, Constantes.MillimeIndicators.SORTIE_TRANSFER);
            BigDecimal currentSortieCli = getSortieCli(compte);

            log.info("  Current SORTIE_CASHOUT: {}", currentCashout);
            log.info("  Current SORTIE_TRANSFER: {}", currentTransfer);
            log.info("  Current SORTIE_CLI (total): {}", currentSortieCli);

            // Calculate what SORTIE_CLI (total) will be after this cashout
            BigDecimal newCashout = currentCashout.add(amount);
            BigDecimal newSortieCli = newCashout.add(currentTransfer);

            // Get SORTIE_MAX limit
            BigDecimal sortieMaxLimit = getLimitForIndicator(compte, Constantes.MillimeIndicators.SORTIE_MAX);

            log.info("  Adding cashout amount: {}", amount);
            log.info("  New SORTIE_CASHOUT would be: {}", newCashout);
            log.info("  New SORTIE_CLI (total) would be: {}", newSortieCli);
            log.info("  SORTIE_MAX limit: {}", sortieMaxLimit);

            // Check the TOTAL against the limit
            if (newSortieCli.compareTo(sortieMaxLimit) > 0) {
                log.error("SORTIE_MAX_EXCEEDED: cashout={}+{}, transfer={}, total={}, limit={}",
                        currentCashout, amount, currentTransfer, newSortieCli, sortieMaxLimit);
                throw new MimException("BUSINESS", 34,
                        String.format("SORTIE_MAX_EXCEEDED: cashout=%s+%s, transfer=%s, total=%s, limit=%s",
                                currentCashout, amount, currentTransfer, newSortieCli, sortieMaxLimit));
            }
        }

        // For TRANSFER: check if new TOTAL outflow (SORTIE_CLI) would exceed SORTIE_MAX
        if ("TRANFOND".equals(operationType)) {
            log.info("TRANSFER validation:");

            BigDecimal currentCashout = getIndicatorValue(compte, Constantes.MillimeIndicators.SORTIE_CASHOUT);
            BigDecimal currentTransfer = getIndicatorValue(compte, Constantes.MillimeIndicators.SORTIE_TRANSFER);
            BigDecimal currentSortieCli = getSortieCli(compte);

            log.info("  Current SORTIE_CASHOUT: {}", currentCashout);
            log.info("  Current SORTIE_TRANSFER: {}", currentTransfer);
            log.info("  Current SORTIE_CLI (total): {}", currentSortieCli);

            // Calculate what SORTIE_CLI (total) will be after this transfer
            BigDecimal newTransfer = currentTransfer.add(amount);
            BigDecimal newSortieCli = currentCashout.add(newTransfer);

            BigDecimal sortieMaxLimit = getLimitForIndicator(compte, Constantes.MillimeIndicators.SORTIE_MAX);

            log.info("  Adding transfer amount: {}", amount);
            log.info("  New SORTIE_TRANSFER would be: {}", newTransfer);
            log.info("  New SORTIE_CLI (total) would be: {}", newSortieCli);
            log.info("  SORTIE_MAX limit: {}", sortieMaxLimit);

            if (newSortieCli.compareTo(sortieMaxLimit) > 0) {
                log.error("SORTIE_MAX_EXCEEDED for TRANSFER: cashout={}, transfer={}+{}, total={}, limit={}",
                        currentCashout, currentTransfer, amount, newSortieCli, sortieMaxLimit);
                throw new MimException("BUSINESS", 34,
                        String.format("SORTIE_MAX_EXCEEDED: cashout=%s, transfer=%s+%s, total=%s, limit=%s",
                                currentCashout, currentTransfer, amount, newSortieCli, sortieMaxLimit));
            }
        }

        log.info("=== validateTransaction END - Validation passed ===");
    }
  @Override
  public Response getRibDocument(Map<String, String> queryMap) {
      try {
          if (queryMap != null && !queryMap.isEmpty()) {
              GetDocument getDocument = Feign.builder()
                      // .encoder(new FormEncoder())
                      .encoder(new SpringFormEncoder())
                      // .decoder(new JacksonDecoder())
                      // .target(GetContract.class, "http://localhost:3003");
                      .target(GetDocument.class, urlPdfGenerated);
              JSONObject queryMapserialized = new JSONObject(queryMap);
              FormData data = new FormData();
              data.setData(queryMapserialized.toString().getBytes(StandardCharsets.UTF_8));
              Response resp = getDocument.rib(data);
              return resp;
          }
      } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
          return null;
      }
      return null;
  }

  @Override
  public Response getReleveDocument(Map<String, String> queryMap) {
      try {
          if (queryMap != null && !queryMap.isEmpty()) {
              GetDocument getDocument = Feign.builder()
                      // .encoder(new FormEncoder())
                      .encoder(new SpringFormEncoder())
                      // .decoder(new JacksonDecoder())
                      // .target(GetContract.class, "http://localhost:3003");
                      .target(GetDocument.class, urlPdfGenerated);
              JSONObject queryMapserialized = new JSONObject(queryMap);
              FormData data = new FormData();
              data.setData(queryMapserialized.toString().getBytes(StandardCharsets.UTF_8));
              Response resp = getDocument.releve(data);
              return resp;
          }
      } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
          return null;
      }
      return null;
  }


  @Override
  public void cloturerCompte (String rib,Long modeCloCompteId) throws MimException
  {

    NiveauCompteEntity niveau;
    ModeOuvCompteEntity modeOuv;
    ModeOuvCloCompteEntity modeOuvCompte=null ;
            ModeCloCompteEntity modeCloCompte= null;

            CompteEntity compte= compteRepository.findFirstByCompteRib(rib);
            if (compte==null){

                log.info("Compte introuvable");          
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.COMPTE_NON_TROUVE);
            }
         
            if (!modeCloCompteRepository.findById(modeCloCompteId).isPresent()){

                throw new MimException("CRUD", ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, "modeCloCompte", modeCloCompteId.toString()     );
            }
                        //  throw new MimException("Unable to find modeCloCompte with id " + modeCloCompteId);

            niveau= compte.getNiveauCompte();
            modeOuv=compte.getModeOuvCompte();
            modeOuvCompte = modeOuvCloCompteRepository.findFirstByNiveauCompteAndModeOuvCompteAndModeCloCompte(niveau, modeOuv, modeCloCompte);
            
            if (modeCloCompte !=null) //penser à throw exception --> mode cloture non autorisé
                log.info("Mode cloture == "+ modeCloCompte.getModeCloCompteDsg());
            if (modeOuv !=null)
                log.info("Mode Ouverture == "+ modeOuv.getModeOuvCompteDsg());
            
            if (niveau !=null)
                log.info("Niveau == "+ niveau.getNiveauCompteDsg());
            WalletEntity wallet = walletRepository.findFirstByCompte(compte);          
            if (getSoldeByIndicateur(compte).floatValue()==0F){        
                compte.setStatutCompte( statutCompteRepository.findFirstByStatutCompteCode( Constantes.MILLIMES_COMPTE_FERME ) );
                wallet.setStatutWallet( statutWalletRepository.findFirstByStatutWalletCode( Constantes.MILLIMES_WALLET_FERME ) );               
            }      
            else{
                compte.setStatutCompte( statutCompteRepository.findFirstByStatutCompteCode( Constantes.MILLIMES_COMPTE_SUSPENDU) );
                wallet.setStatutWallet( statutWalletRepository.findFirstByStatutWalletCode( Constantes.MILLIMES_WALLET_SUSPENDU ) );   
            }  
            
           

  }

  @Autowired
  DocInYRepository docinyRepo;
   // @Autowired
    //private WalletService walletService;

    public CompteExtended findFirstByNumTelGestion( String telgestion)throws MimException {

        WalletEntity wallet=    
        walletRepository.findFirstByWalletNoTelGestionAndStatutWallet_StatutWalletCodeNot(telgestion,"FERMEE") ;

        if (wallet==null )
        wallet=walletRepository.findFirstByWalletNoTelGestionAndStatutWallet_StatutWalletCode(telgestion,"FERMEE") ;

       // WalletEntity wallet = walletService.getWalletByNoTelGestion(telgestion);

        CompteEntity cp = null;
        CompteExtended cpResponse = null;
        if (wallet != null) {
            cp = wallet.getCompte();

            List<DocInYEntity> docs = docinyRepo.findByComptey(cp);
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
            .compteSolde( getSoldeByIndicateur(cp).floatValue())
            .build();
        }
        return cpResponse;
    }

}
