package com.proxy.pay.services.impl;

import java.io.IOException;
import java.nio.file.*;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.proxy.pay.entities.NationaliteEntity;
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.CompteExtended;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.DocInEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.ProfessionEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.AlreadyExistsException;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.NationaliteRepository;
import com.proxy.pay.repositories.PMRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.ProfessionRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DocINYService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.WalletService;

@Service
public class DocInYServiceImpl implements DocINYService {
    @Autowired
    private DocInYRepository docInYRepository;

    @Autowired
    private PPRepository ppRepository;

    @Autowired
    private PMRepository pmRepository;

    @Autowired
    private DocInRepository docInRepository;

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private WalletRepository walletRepository;
    


    @Autowired
    private CompteService compteService;
    // @Value("${entity.name.partenaire}")
    private String entityName = "DocInY";
    private static final String DATE_FORMAt = "dd/MM/yyyy";

    @Override
    public DocInYEntity create(DocInYEntity entity) throws Exception {
        // if (!DocInYRepository.findBy(entity.getCode(),
        // entity.getTypePartenaire()).isEmpty())
        // throw new Exception("The Code " +entity.getCode()+" is already used for "+
        // entityName);
        // DateFormat dateFormat = new SimpleDateFormat(DATE_FORMAt);
        // entity.setDocInDateDelivrance(dateFormat.parse(entity.getDocInDateDelivrance().toString()));
        // System.out.println("DocInY service create called");
        return docInYRepository.save(entity);
    }

    @Override
    public DocInYEntity update(Long id, DocInYEntity entity) throws Exception {
        if (!docInYRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        // if
        // ((!DocInYRepository.findById(id).get().getIdDocInY().equals(entity.getCode()))
        // &&
        // !DocInYRepository.findById(entity.getIdDocInY(),
        // entity.getTypePartenaire()).isEmpty() )
        // throw new Exception("The Code " +entity.getIdDocInY()+" is already used for
        // "+ entityName);

        entity.setDocInId(id);
        return docInYRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!docInYRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        docInYRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public DocInYEntity getOne(Long id) throws Exception {
        if (!docInYRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return docInYRepository.findById(id).get();
    }

    @Override
    public List<DocInYEntity> getAll() {

        List<DocInYEntity> listDocInY = new ArrayList<DocInYEntity>();
        docInYRepository.findAll().forEach(listDocInY::add);
        return listDocInY;
    }

    // @Override
    // public List<DocInYEntity> findByNomDocInY(String nom) {
    // return DocInYRepository.findByNom(nom);
    // }

    @Override
    public Page<DocInYEntity> getAll(Pageable pageable) {
        Page<DocInYEntity> DocInYpage = docInYRepository.findAll(pageable);
        return new PageImpl<>(DocInYpage.getContent(), pageable, DocInYpage.getTotalElements());

    }

    @Transactional(rollbackFor = {SQLException.class})
    @Override
    public DocInYEntity addFereignKDocInY(Long docinxId, Long personneId, String typeP, Long personneIdMand,
            Long compteId, Long docInYId) throws Exception {

        DocInEntity docInx = null;
        PPEntity personnep = null;
        PPEntity personneMand = null;
        PMEntity personnem = null;
        DocInYEntity docInY = null;

        CompteEntity compte = null;
        try {
            if (!docInRepository.findById(docinxId).isPresent())
                throw new Exception("Unable to find  docinId with id " + docinxId);

            if (typeP.equals("P") && personneId!=-1) {
                if (!ppRepository.findById(personneId).isPresent())
                    throw new Exception("Unable to find personne physique with id " + personneId);

            }
            if (typeP.equals("M") && personneId!=-1) {
                if (!pmRepository.findById(personneId).isPresent())
                    throw new Exception("Unable to find personne morale  with id " + personneId);
            }

            if (!docInYRepository.findById(docInYId).isPresent())
                throw new Exception("Unable to find YDocIN with id " + docInYId);

            
            docInx = docInRepository.getById(docinxId);
            //check unicity of dociny, 
            

            ///
            if (typeP.equals("P") && personneId!=-1)
                personnep = ppRepository.getById(personneId);
            
            if (typeP.equals("M")&& personneId!=-1)
                personnem = pmRepository.getById(personneId);

            if ( personneIdMand!=-1) 
            personneMand = ppRepository.getById(personneIdMand);

            compte = compteRepository.getById(compteId);
            docInY = docInYRepository.getById(docInYId);


            DocInYEntity dociny= docInYRepository.findFirstByPersonnepTituAndPersonnemTituAndPersonnepMandAndDocinAndComptey(
                personnep,
                personnem,
                personneMand,
                docInx,
                compte
            );
            if (dociny!=null && compte !=null ){
              throw new AlreadyExistsException("Dociny exists: ","compte: "+ compte.getCompteRib());
            }

            docInY.setDocin(docInx);
            if (typeP.equals("M"))
                docInY.setPersonnemTitu(personnem);
            if (typeP.equals("P"))
                docInY.setPersonnepTitu(personnep);

            docInY.setPersonnepMand(personneMand);

            docInY.setComptey(compte);
            // DocInY1Repository.save(DocInY);
        } catch (SQLException sqlException) {
            // System.out.println(sqlException.getMessage());
        }

        return docInY;

    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        docInYRepository.deleteDocInYByIds(Arrays.asList(ids));
        return true;
    }

    @Override
    public DocInYEntity findFirstByCodeAndNumPiece(String numPiece , String code, 
                                                   String typePersonne, String codeDocinX) {

        DocInYEntity doc = null;
        PPEntity pp = ppRepository.findByPpNoPieceIdentite(numPiece);
        DocInEntity docinx=docInRepository.findFirstByDocInCode(codeDocinX);
        PMEntity pmTitu = pmRepository.findByPmNoPieceIdentite(numPiece);

        if (typePersonne.endsWith("P") && (pp!=null)) {
         
            doc = docInYRepository.findFirstByPersonnepTituAndDocin(pp, docinx);

            if (doc == null) {
                doc = docInYRepository.findFirstByPersonnepMandAndDocin(pp,docinx);
            }

        }

        if (doc == null && typePersonne.endsWith("M") && (pmTitu!=null)){
           
            doc = docInYRepository.findFirstByPersonnemTitu(pmTitu);
        }

        if (doc != null) {
            Path path = Paths.get(doc.getDocInImageScanPath());
            try {
                byte[] bytes = Files.readAllBytes(path);
                doc.setDocInYImageScan(bytes);
            } catch (IOException ioe) {

            }
        }

        return doc;

    }

    @Autowired
    WalletService walletService;

    @Transactional
    @Override
    public CompteExtended findFirstByNumTelGestion(String telgestion) throws MimException {

        WalletEntity wallet = walletService.getWalletByNoTelGestion(telgestion);

        CompteEntity cp = null;
        CompteExtended cpResponse = null;
        if (wallet != null) {
            cp = wallet.getCompte();

            List<DocInYEntity> docs = docInYRepository.findByComptey(cp);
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
            .wallet(wallet)
            .compteSolde(compteService.getSoldeByIndicateur(cp).floatValue())
            .build();

        }

        return cpResponse;
    }

    @Autowired
    PPService ppService;

    public CompteExtended findCompteExByCodePieceAndNumPieceOfMand(String code, 
                                                String numPiece,String typePersonne)throws MimException {

        PPEntity ppMand = ppService.findBypNoPieceIdentite(numPiece,code);
        List<DocInYEntity> mandDocs= docInYRepository.findByPersonnepMand(ppMand);

        CompteEntity cp = null;
        CompteExtended cpResponse = null;
        if (mandDocs != null && mandDocs.size()>0) {
          
            Optional<DocInYEntity> opdociny = mandDocs.stream()
                    .filter(d -> d.getComptey().getStatutCompte().getStatutCompteCode().equals("FERME")  ).findFirst();

        
            DocInYEntity dociny, dociny2, dociny3;
            PPEntity ppTitu=null;
            PMEntity pmTitu=null;

            if (opdociny.isPresent())  {dociny=opdociny.get(); ppMand=dociny.getPersonnepMand(); }
       
            if (ppMand==null && ppTitu!=null) ppMand=ppTitu;
            // docs.forEach(d->System.out.println(d.getDocinx().getDocInCode()));
            WalletEntity wallet = walletRepository.findFirstByCompte(cp);

            cpResponse=CompteExtended.builder()
            .personnePTitu(ppTitu)
            .personneMTitu(pmTitu)
            .personnePMand(ppMand)

            .compteRib(cp.getCompteRib())
            .wallet(wallet)
            .compteSolde(compteService.getSoldeByIndicateur(cp).floatValue())
            .build();

        }

        return cpResponse;
    }

    @Override
    public List<DocInYEntity> findByRib(String rib) throws MimException {
      
        return docInYRepository.findAllByComptey_CompteRib( rib).orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
    
    }








}
