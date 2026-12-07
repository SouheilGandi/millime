package com.proxy.pay.helpers.mapper;


import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.StatutViremEntity;
import com.proxy.pay.entities.ViremEntity;
import com.proxy.pay.entities.ViremHistEntity;
import com.proxy.pay.helpers.RIB;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.StatutViremRepository;

public class ViremMapper {

    // Method to map a List<ViremEntity> to List<ViremHistEntity>
    public static List<ViremHistEntity> mapToViremHistEntities(List<ViremEntity> readyvirems) {
        return readyvirems.stream()
                .map(ViremMapper::mapToViremHistEntity)
                .collect(Collectors.toList());
    }

    // Method to map a single ViremEntity to ViremHistEntity using Lombok's @Builder
    private static ViremHistEntity mapToViremHistEntity(ViremEntity viremEntity) {

        //  Optional<StatutViremEntity> opStatutTransEntity = statutViremRepository
        //     .findFirstByStatutViremCode();

        RIB doRib = new RIB(viremEntity.getViremDoRib());
        RIB benRib = new RIB(viremEntity.getViremBenRib());
        
        //String insFinDoCodeNum=String.format("%1$3s",viremEntity.getInsFinDoCodeNum() ).replace(' ', '0');

        return ViremHistEntity.builder()
                .viremHistId(viremEntity.getViremId())
                .statutViremHist(viremEntity.getStatutVirem())
               // .statutViremHistCode(viremEntity.getStatutViremCode())
                .statutViremHistCode(                Constantes.MILLIMES_CODE_STATUT_VIREM_EXECUTE                )

                .viremHistSens(determineEmisRecu(viremEntity.getInsFinDoCodeNum() ,doRib,benRib))
                .viremHistCanal(viremEntity.getViremCanal())
                .viremHistNo(viremEntity.getViremNo())
                .viremHistDate(viremEntity.getViremDate())
                .viremHistPerm(viremEntity.getViremPerm())
                .viremHistPermNo(viremEntity.getViremPermNo())
                .switchPaiCode(viremEntity.getSwitchPaiCode())
                .typeOpCode(viremEntity.getTypeOpCode())
                .typeOpSwitchPaiCode(viremEntity.getTypeOpSwitchPaiCode())
                .viremHistCreationNo(viremEntity.getViremCreationNo())
                .viremHistCreationDate(viremEntity.getViremCreationDate())
                .insFinDoCodeNum(viremEntity.getInsFinDoCodeNum())
                .viremHistDoRib(viremEntity.getViremDoRib())
                .viremHistDoNom(viremEntity.getViremDoNom())
                .insFinBenCodeNum(viremEntity.getInsFinBenCodeNum())
                .viremHistBenRib(viremEntity.getViremBenRib())
                .viremHistBenNom(viremEntity.getViremBenNom())
                .viremHistMontant(viremEntity.getViremMontant())
                .deviseCodeNum(viremEntity.getDeviseCodeNum())
                .viremHistLibelle(viremEntity.getViremLibelle())
                .viremHistEcheance(viremEntity.getViremEcheance())
                .viremHistClearingDate(viremEntity.getViremClearingDate())
                .viremHistRejetDate(viremEntity.getViremRejetDate())
                .motifRejetCode(viremEntity.getMotifRejetCode())
                .SysUser(viremEntity.getSysUser())
                .SysAction(viremEntity.getSysAction())
                .SysAdresseIp(viremEntity.getSysAdresseIp())
                .SysDate(viremEntity.getSysDate())
                .build();
    }



    public static String determineEmisRecu( String insFinDoCodeNum,RIB ribDo, RIB ribBen) {
       // InsFinEntity instExploitant = insFinRepository.findFirstByInsFinBoolMillimePayTrue();
        //String bankCode=instExploitant.getInsFinCode();

        boolean matchesDo = insFinDoCodeNum.equals(ribDo.getBankCode());
        boolean matchesBen = insFinDoCodeNum.equals(ribBen.getBankCode());
    
        if (matchesDo && matchesBen) {
            return "EmisRecu";
        } else if (matchesDo) {
            return "Emis";
        } else if (matchesBen) {
            return "Recu";
        } else {
            return "Unknown"; // In case neither matches, you can handle this as you prefer
        }
    }



}
