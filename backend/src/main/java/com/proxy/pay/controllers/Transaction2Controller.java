package com.proxy.pay.controllers;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.entities.TransactionEntity;
// import com.proxy.pay.models.TransactionModel;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.services.TransactionService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/transaction", produces = MediaType.APPLICATION_JSON_VALUE)
public class Transaction2Controller extends BaseController<TransactionEntity, Transaction2Model, Long>{
    @Autowired
    private TransactionService TransactionService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<TransactionEntity>> getOne(@PathVariable String name) {
        List<TransactionEntity> Transactions =  TransactionService.getAll();
        // TransactionModel=new ArrayList<TransactionEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(Transactions);
    }

    @GetMapping("/user")
    public ResponseEntity<List<Transaction2Model>> getByUser(      
        @RequestParam String don,
        @RequestParam String ben        
        ) throws Exception {
        
        //List<TransactionEntity> transactions =  TransactionService.getAllTransByUser(don,ben);
        List<TransactionEntity> transactions =  TransactionService.getAllTransAndOtpByUser(don,ben);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        List <Transaction2Model> transModels = transactions.stream().map(t->{

            String nomPrenom = ((t.getTransDoPassNom()!=null)?t.getTransDoPassNom():"" )+ " " +
            ((t.getTransDoPassPrenom()!=null)?t.getTransDoPassPrenom():"");

            String typePiece="";
            if ( t.getTypePieceIdentDoPass() != null)
             typePiece=t.getTypePieceIdentDoPass().getPieceIdentiteCode();
            
            return Transaction2Model.builder()
           


                                    .statusCode(t.getStatutTrans()!=null?t.getStatutTrans().getStatutTransDsg():null)
                                    .soldeApres(t.getTransDoClientSoldeApres()!=null ? t.getTransDoClientSoldeApres().floatValue():0)
                                    .soldeBeneficiaireApres(t.getTransBenClientSoldeApres()!=null ? t.getTransBenClientSoldeApres().floatValue() :0)

                                    .soldeAvant(t.getTransDoClientSoldeAvant()!=null ? t.getTransDoClientSoldeAvant().floatValue():0)
                                    .soldeBeneficiaireAvant(t.getTransBenClientSoldeAvant()!=null ? t.getTransBenClientSoldeAvant().floatValue() :0)

                                    .transReference(t.getTransRef())
                                    .transInfoLibre(t.getTransInfoLibre())
                                    .transDoPassIdent(t.getTransDoPassPieceIdentNo())
                                    .transDoPassTypeIdent(typePiece)
                                    //.transDoPassTypeIdent("CIN")
                             
                                    .transDoPassNomPrenom(nomPrenom)
                                    .transDoPassIdent(t.getTransDoPassPieceIdentNo())

                                    .telBeneficiaire(t.getTransBenClientTelMobileNo())
                                    .telDonneur(t.getTransDoClientTelMobileno())
                                    .transOTP(t.getTransJetonEmisNo())
                                    
                     .transJetonEmisExpireDate(t.getTransJetonEmisExpireDate()!=null ?t.getTransJetonEmisExpireDate().format (formatter):"")

                                    
                                    .tva(   t.getTransCommTva() !=null ?  t.getTransCommTva().floatValue() :0         )
                                    .commHT(t.getTransCommHt() !=null ? t.getTransCommHt().floatValue( )   :0      )
                                    .montant( t.getTransMontNominal()!=null ? t.getTransMontNominal().floatValue() :0       )
                                    .canal(t.getTransProviderChannel())
                                    
                                    .codeOperation(  t.getTypeOperation() !=null ?t.getTypeOperation() .getOperationDsg():"")
                                    .paymentDatetime(t.getTransDate()!=null ?t.getTransDate().format (formatter):"")
        .institutionEmetteur ((t.getInsFinProvider()!=null)?t.getInsFinProvider().getInsFinCode():"")
        .institutionBenificiaire    ((t.getInsFinReceiver()!=null)?t.getInsFinReceiver().getInsFinCode():"")
       .codeOp(  t.getTypeOperation() !=null ?t.getTypeOperation() .getOperationCode():"")
                                    
                                    .build();

        }).collect( Collectors.toList());

 
        return ResponseEntity.status(HttpStatus.OK).body(transModels);
    }




    @GetMapping("/userbymonths")
    
    public ResponseEntity<List<Transaction2Model>> getByUserNMonthsAgo(
        
        @RequestParam String don,
        @RequestParam String ben,
        @RequestParam(name="months", required = false, defaultValue ="1" ) int months
        
        ) throws Exception {

        
        //List<TransactionEntity> transactions =  TransactionService.getAllTransByUser(don,ben);
        List<TransactionEntity> transactions =  TransactionService.getAllTransByUserNMothsAgo(don,ben,months);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        List <Transaction2Model> transModels = transactions.stream().map(t->{

            String nomPrenom = ((t.getTransDoPassNom()!=null)?t.getTransDoPassNom():"" )+ " " +
            ((t.getTransDoPassPrenom()!=null)?t.getTransDoPassPrenom():"");

            String typePiece="";
            if ( t.getTypePieceIdentDoPass() != null)
             typePiece=t.getTypePieceIdentDoPass().getPieceIdentiteCode();

             float montant=t.getTransMontNominal()!=null ? t.getTransMontNominal().floatValue() :0  ;
             if ( t.getTransDoClientTelMobileno() != null && t.getTransDoClientTelMobileno().equals(don))
                 montant*=-1;
            
            return Transaction2Model.builder()
                                    .soldeApres(t.getTransDoClientSoldeApres()!=null ? t.getTransDoClientSoldeApres().floatValue():0)
                                    .soldeBeneficiaireApres(t.getTransBenClientSoldeApres()!=null ? t.getTransBenClientSoldeApres().floatValue() :0)

                                    .soldeAvant(t.getTransDoClientSoldeAvant()!=null ? t.getTransDoClientSoldeAvant().floatValue():0)
                                    .soldeBeneficiaireAvant(t.getTransBenClientSoldeAvant()!=null ? t.getTransBenClientSoldeAvant().floatValue() :0)

                                    .transReference(t.getTransRef())
                                    .transInfoLibre(t.getTransInfoLibre())
                                    .transDoPassIdent(t.getTransDoPassPieceIdentNo())
                                    .transDoPassTypeIdent(typePiece)
                                    //.transDoPassTypeIdent("CIN")
                             
                                    .transDoPassNomPrenom(nomPrenom)
                                    .transDoPassIdent(t.getTransDoPassPieceIdentNo())

                                    .telBeneficiaire(t.getTransBenClientTelMobileNo())
                                    .telDonneur(t.getTransDoClientTelMobileno())
                                    .transOTP(t.getTransJetonEmisNo())
                                    
                     .transJetonEmisExpireDate(t.getTransJetonEmisExpireDate()!=null ?t.getTransJetonEmisExpireDate().format (formatter):"")

                                    
                                    .tva(   t.getTransCommTva() !=null ?  t.getTransCommTva().floatValue() :0         )
                                    .commHT(t.getTransCommHt() !=null ? t.getTransCommHt().floatValue( )   :0      )
                                    .montant( montant     )
                                    .canal(t.getTransProviderChannel())
                                    
                                    .codeOperation(  t.getTypeOperation() !=null ?t.getTypeOperation() .getOperationDsg():"")
                                    .paymentDatetime(t.getTransDate()!=null ?t.getTransDate().format (formatter):"")
        .institutionEmetteur ((t.getInsFinProvider()!=null)?t.getInsFinProvider().getInsFinCode():"")
        .institutionBenificiaire    ((t.getInsFinReceiver()!=null)?t.getInsFinReceiver().getInsFinCode():"")
                                    .build();

        }).collect( Collectors.toList());

        // TransactionModel=new ArrayList<TransactionEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(transModels);
    }
    @GetMapping("/users")
    public ResponseEntity<List<TransactionEntity>> getAllTransactions(      
        ) throws Exception {

        
        List<TransactionEntity> transactions =  TransactionService.getAllTransactions();

 
        return ResponseEntity.status(HttpStatus.OK).body(transactions);
    }

    @GetMapping("/transOtpAndReclams")
    public ResponseEntity<List<Transaction2Model>> getAllTransOtpAndReclamByUser(  @RequestParam String don,     
    @RequestParam String ben)     
    throws Exception {
    
    List<TransactionEntity> transactions =  TransactionService.getAllTransOtpAndReclamByUser(   
         don,     
         ben);


         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

         List <Transaction2Model> transModels = transactions.stream()         
         .sorted((t2, t1) ->(t1.getTransDate()==null || t2.getTransDate()==null) ?0: t1.getTransDate().compareTo(t2.getTransDate()))
         .map(t->{
 
             String nomPrenom = ((t.getTransDoPassNom()!=null)?t.getTransDoPassNom():"" )+ " " +
             ((t.getTransDoPassPrenom()!=null)?t.getTransDoPassPrenom():"");
 
             String typePiece="";
             if ( t.getTypePieceIdentDoPass() != null)
              typePiece=t.getTypePieceIdentDoPass().getPieceIdentiteCode();
             
             return Transaction2Model.builder()
                .transBenPassIdent(t.getTransBenPassPieceIdentNo())
                .transBenPassTypeIdent(t.getTypePieceIdentBenPassCode())
                .transBenPassNomPrenom(t.getTransBenPassNom() + t.getTransBenPassPrenom())

                .qrCode(t.getTransQrcode())
                .transId(t.getTransId())
                .facturierCode(t.getFacturierCode())
                .transFacturierCritereValue(t.getTransFacturierCritereValue())
                .transTypeOpRef(t.getTransTypeOpRef())
                .paymentReference(t.getTransProviderPaymentReference())
                .soldeApres(t.getTransDoClientSoldeApres()!=null ? t.getTransDoClientSoldeApres().floatValue():0)
                .soldeBeneficiaireApres(t.getTransBenClientSoldeApres()!=null ? t.getTransBenClientSoldeApres().floatValue() :0)
 
                .soldeAvant(t.getTransDoClientSoldeAvant()!=null ? t.getTransDoClientSoldeAvant().floatValue():0)
                .soldeBeneficiaireAvant(t.getTransBenClientSoldeAvant()!=null ? t.getTransBenClientSoldeAvant().floatValue() :0)
 

                
                                     .transReference(t.getTransRef())
                                     .transInfoLibre(t.getTransInfoLibre())
                                     .transDoPassIdent(t.getTransDoPassPieceIdentNo())
                                     .transDoPassTypeIdent(typePiece)
                                     //.transDoPassTypeIdent("CIN")
                              
                                     .transDoPassNomPrenom(nomPrenom)
                                     .transDoPassIdent(t.getTransDoPassPieceIdentNo())
 
                                     .telBeneficiaire(t.getTransBenClientTelMobileNo())
                                     .telDonneur(t.getTransDoClientTelMobileno())
                                     .transOTP(t.getTransJetonEmisNo())
                                     
                      .transJetonEmisExpireDate(t.getTransJetonEmisExpireDate()!=null ?t.getTransJetonEmisExpireDate().format (formatter):"")
 
                                     
                                     .tva(   t.getTransCommTva() !=null ?  t.getTransCommTva().floatValue() :0         )
                                     .commHT(t.getTransCommHt() !=null ? t.getTransCommHt().floatValue( )   :0      )
                                     .montant( t.getTransMontNominal()!=null ? t.getTransMontNominal().floatValue() :0       )
                                     .canal(t.getTransProviderChannel())
                                     
                                     .codeOperation(  t.getTypeOperation() !=null ?t.getTypeOperation() .getOperationDsg():"")
        .paymentDatetime(t.getTransDate()!=null ?t.getTransDate().format (formatter):"")
        .institutionEmetteur ((t.getInsFinProvider()!=null)?t.getInsFinProvider().getInsFinCode():"")
        .institutionBenificiaire    ((t.getInsFinReceiver()!=null)?t.getInsFinReceiver().getInsFinCode():"")
        .codeOp(  t.getTypeOperation() !=null ?t.getTypeOperation() .getOperationCode():"")
        .ribBeneficiaire(Tools.findFirstNonNullAndNotEmpty(    t.getTransBenClientRib(),t.getTransBenPassRib()))                                                  
        .build();                                
         }).collect( Collectors.toList());
 
  
 
        return ResponseEntity.status(HttpStatus.OK).body(transModels);
    }
    


    
    
}