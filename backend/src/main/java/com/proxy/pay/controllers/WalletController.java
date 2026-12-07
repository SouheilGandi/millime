package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.CompteExtended;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.SwitchWalletModel;
import com.proxy.pay.models.WalletModel;
import com.proxy.pay.models.SwitchWalletModel.SwitchWalletAddResultModel;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.services.MBPaymentService;
import com.proxy.pay.services.WalletService;

import lombok.extern.slf4j.Slf4j;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/wallet", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class WalletController extends BaseController<WalletEntity, WalletModel, Long> {
    @Autowired
    private WalletService walletService;

    @Autowired
    MBPaymentService mbPaymentService;

    @Autowired
    PPRepository ppRepository;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<WalletEntity>> getOne(@PathVariable String name) {
        List<WalletEntity> wallet = walletService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(wallet);
    }

    @PutMapping("/{compteId}/{idPersonne}/cp/{walletId}")
    public ResponseEntity<Object> addFereignKCompte(@PathVariable Long compteId,
            @PathVariable Long idPersonne,
            @PathVariable Long walletId

    ) throws Exception {
        WalletEntity walletEntity = null;
        try {
            walletEntity = walletService.addFereignKWallet(compteId, walletId);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }

        try {
            notifyTheSwitch(walletEntity, idPersonne);
        } catch (Exception e) {
            log.error("le switch n'a pas pu être contacté");
        }

        return ResponseEntity.status(HttpStatus.OK).body(walletEntity);
    }

    @GetMapping("/{cin}/cin")
    public ResponseEntity<WalletEntity> getWalletByCin(@PathVariable String cin) {

        WalletEntity wallet = walletService.getWalletByCin(cin);
        log.info("getWalletByCin " + cin + " " + ((wallet != null) ? "found " : "not found"));
        return ResponseEntity.status(HttpStatus.OK).body(wallet);
    }

    @GetMapping("/{rne}/rne")
    public ResponseEntity<WalletEntity> getWalletByRNE(@PathVariable String rne) {

        WalletEntity wallet = walletService.getWalletByRNE(rne);
        return ResponseEntity.status(HttpStatus.OK).body(wallet);
    }

    @GetMapping("/public/{tel}/tel")
    public ResponseEntity<String> getNoTelGestionEtat(@PathVariable String tel) {

        String TelUtilisable = walletService.getNoTelGestionEtat(tel);
        return ResponseEntity.status(HttpStatus.OK).body(TelUtilisable);
    }

    @GetMapping("/{tel}/wallet")
    public ResponseEntity<WalletEntity> getWalletByNoTelGestion(@PathVariable String tel) {

        WalletEntity wallet = walletService.getWalletByNoTelGestion(tel);
        return ResponseEntity.status(HttpStatus.OK).body(wallet);
    }

    @GetMapping("/email")
    public ResponseEntity<String> getEmailGestionEtat(@RequestParam String user,
            @RequestParam String domaine,
            @RequestParam String suffixe) throws MimException {

        String EmailUtilisable = null;
        if (user != null && domaine != null && suffixe != null)
            EmailUtilisable = walletService.getEmailGestionEtat(user + '@' + domaine + '.' + suffixe);
        return ResponseEntity.status(HttpStatus.OK).body(EmailUtilisable);
    }

    public void notifyTheSwitch(WalletEntity walletEntity, Long ppId) throws MimException{
        // Long compteId,
        // Long walletId,
        // String ServiceProvider,
        // String IdSession,
        // String IdWallet,
        // String IdentityType,
        // String IdentityValue,
        // String Msisdn,
        // String FullName

        // ) {

        CompteExtended cpEx = walletService.findFirstByNumTelGestion(walletEntity.getWalletNoTelGestion());
        PPEntity ppEntity = ppRepository.getById(ppId);

        SwitchWalletModel switchWalletAddModel = SwitchWalletModel.builder()
                .fullName(ppEntity.getPpNom() + ' ' + ppEntity.getPpPrenom())
                .serviceProvider(Constantes.Transaction.MillimeParams.CODE_ETAB)
                .idSession("idSession")
                .idWallet(walletEntity.getWalletNo())
                .msisdn(walletEntity.getWalletNoTelGestion())
                .identityType(Constantes.Transaction.IdentityType.CIN)
                .identityValue(ppEntity.getPpNoPieceIdentite())
                .build();

        mbPaymentService.notifyTheSwitch(switchWalletAddModel);

        // return ResponseEntity.status(HttpStatus.OK).body(EmailUtilisable);
    }

    @PostMapping("/initdefault") 
    public ResponseEntity<String> initWalletParDefaut(@RequestParam ("userTel")  String userTel ) throws MimException{
      
        CompteExtended cpEx = walletService.findFirstByNumTelGestion(userTel);

        SwitchWalletModel switchWalletAddModel = SwitchWalletModel.builder()
                .serviceProvider(Constantes.Transaction.MillimeParams.CODE_ETAB)
                .idSession("1644658552658")
                .idWallet(cpEx.getWallet().getWalletNo())
                .msisdn(userTel)
                .build();

        String res=null;
        try{
              res=  mbPaymentService.initSetDefault(switchWalletAddModel);
        }
        catch(Exception ex){
            log.error(userTel+" initWalletParDefaut ", ex);
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @PostMapping("/confirmdefault") 
    public ResponseEntity<String> confirmWalletParDefaut(@RequestParam ("userTel")  String userTel, @RequestParam ("otp")  String otp ) throws MimException {
      
        CompteExtended cpEx = walletService.findFirstByNumTelGestion(userTel);

        SwitchWalletModel switchWalletAddModel = SwitchWalletModel.builder()
                .serviceProvider(Constantes.Transaction.MillimeParams.CODE_ETAB)
                .idSession("1644658552658")
                .idWallet(cpEx.getWallet().getWalletNo())
                .msisdn(userTel)
                .otp(otp)
                .build();

        String res=null;
        try{
              res=  mbPaymentService.confirmSetDefault(switchWalletAddModel) ;
        }
        catch(Exception ex){
            log.error(userTel+" confirmSetDefault ", ex);
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }


    @GetMapping("/getisdefault/{userTel}") 
    public ResponseEntity< SwitchWalletAddResultModel> getIsDefault(@PathVariable  String userTel )throws MimException {
      
        CompteExtended cpEx = walletService.findFirstByNumTelGestion(userTel);

        SwitchWalletModel switchWalletAddModel = SwitchWalletModel.builder()
                .serviceProvider(Constantes.Transaction.MillimeParams.CODE_ETAB)
                .idSession("1644658552658")
                .idWallet(cpEx.getWallet().getWalletNo())
                .build();

            SwitchWalletModel.SwitchWalletAddResultModel res=null;
        try{
              res=  mbPaymentService.getIsDefault(switchWalletAddModel) ;
        }
        catch(Exception ex){
            log.error(userTel+" getIsDefault error");
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @GetMapping("/getStatus/{userTel}") 
    public ResponseEntity< SwitchWalletAddResultModel> getStatus(@PathVariable  String userTel  ) throws MimException {
      
        CompteExtended cpEx = walletService.findFirstByNumTelGestion(userTel);
        boolean onus=false;

        if (cpEx !=null)
            onus=true;
        else
            return ResponseEntity.status(HttpStatus.OK).body(null);



        String pieceCode=onus?cpEx.getPersonnePMand().getPieceIdentite().getPieceIdentiteCode():null;
        SwitchWalletModel switchWalletAddModel = SwitchWalletModel.builder()
                .serviceProvider(Constantes.Transaction.MillimeParams.CODE_ETAB)
                .idSession("1644658552658")
                .idWallet(onus?cpEx.getWallet().getWalletNo():null)
                .msisdn(userTel)
                .identityType(onus?(pieceCode.equals("CIN")?"00":"02"):null)
                .identityValue(onus?cpEx.getPersonnePMand().getPpNoPieceIdentite():null)
                .build();

            SwitchWalletModel.SwitchWalletAddResultModel res=null;
        try{
              res=  mbPaymentService.getStatus(switchWalletAddModel) ;
        }
        catch(Exception ex){
            log.error(userTel+" getStatus error");
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    







}