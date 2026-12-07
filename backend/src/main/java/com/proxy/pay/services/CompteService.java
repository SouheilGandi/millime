package com.proxy.pay.services;



import com.proxy.pay.entities.*;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.CompteModel;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import feign.Response;



public interface CompteService extends BaseService<CompteEntity, CompteModel,Long> {


    void validateTransaction(CompteEntity compte, BigDecimal amount, String operationType)
            throws MimException;

    Response getRibDocument       (Map<String, String> queryMap);
    Response getReleveDocument       (Map<String, String> queryMap);





    ResponseEntity<CompteEntity> findFirstByPersonneM(  String codePieceidentite,
                                                        String numPiece ) throws MimException;

    ResponseEntity<CompteEntity> findFirstByPersonneP(  String codePieceidentite,
                                                        String numPiece ) throws MimException;

    ResponseEntity<CompteEntity> findFirstByPersonnePMand(  String codePieceidentite,
                                                        String numPiece );                                                        

                                                        public String genererRib(String niv) ;

    @Transactional(rollbackFor = SQLException.class)
    CompteEntity addFereignKCompte(Long statutCompteId, Long deviseId, Long niveauCompteId,
                                   Long personneId, String typePersonne, Long modeOuvCompteId,
                                   Long personneIdMand, Long compteId,
                                   DemNewCompteEntity demande,
                                   String walletNoTelGestion, String walletEmailGestion,
                                   String walletNoTelSecours, String walletEmailSecours) throws Exception;

    public Optional<CompteEntity> findFirstByWallet (WalletEntity wallet) ;

    String getNumClientCommunWalletRib();

    public void initIndicateursCompte(CompteEntity c);



    //public String  genererWalletNo() {
    //    //                             1            1                  2                2                               12 ====  18
    //    var num = this.yWalletCodeSwitch + this.yZero + this.codeBank + this.WalletType + this.numClientCommunWalletRib;
    //    var walletKey = Tools.luhnKey(num);
    //    return num + walletKey;
    //  }
    @Transactional
    String genererWalletNo(DemNewCompteEntity demande, String numClientCommunWalletRib);

    public BigDecimal getSoldeByIndicateur(CompteEntity cp) throws MimException;

    BigDecimal getLimitForIndicator(CompteEntity compte, String indicatorCode) throws MimException;

    public BigDecimal setSoldeByIndicateur(CompteEntity cp, BigDecimal solde);

    //public float setValeurIndicateur(CompteEntity cp,String indicateur,Float valeur);
    public BigDecimal getValeurIndicateur(CompteEntity cp,String indicateur);

    // public float ajouterValeurAIndicateur(CompteEntity cp,String indicateur,Float valeur);
    public void ajouterValeurAIndicateur(CompteEntity cp,String indicateur, BigDecimal valeur) throws MimException;
    // public BigDecimal ajouterValeurAIndicateur(CompteEntity cp,String indicateur, BigDecimal valeur, RoleEntity caisse) throws MimException;



    
    public BigDecimal setValeurIndicateur(CompteEntity cp,String indicateur,BigDecimal valeur);

    BigDecimal getSortieCli(CompteEntity compte) throws MimException;

    public BigDecimal checkAjouterValeurAIndicateur(CompteEntity cp, String indicateur, BigDecimal valeur) throws MimException;

    void cloturerCompte (String rib,Long modeCloCompteId) throws MimException;    
    public CompteExtended findFirstByNumTelGestion(@PathVariable String telgestion)throws MimException ;


           
}
