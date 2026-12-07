package com.proxy.pay.models;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class CategorieAgentPaiEntity.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemNewAdrTituModel {


    private Long                demNewAdrTituId;

    private LocalDate           demNewAdrTituEmisDate;

    private String              demNewAdrTituNewAdr;

    private String              demNewAdrTituInfoLibre;

	private StatutDemandeModel  statutDemande;

	private UniteGestionModel   uniteGestion;

    private PpModel             personnepTitu;

    private PpModel             personnepMand;

    private PmModel             personnemTitu;

}
