package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.validation.constraints.NotNull;
import lombok.*;


@EntityListeners(EncryptionEntityListener.class)
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yRole")
public class RoleEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "yRoleId")
	private Long roleId;

	@NotNull
	@Column(name = "yRoleMatricule",length=20,unique=true)
	private String roleMatricule;

	@NotNull
	@Column(name = "yRolePrenom",length=64)
	private String rolePrenom;

	@NotNull
	@Column(name = "yRoleNom",length=64)
	private String roleNom;

	@NotNull
    @Column(name = "yRoleBoolStatut")
    private boolean roleBoolStatut;

	@NotNull
    @Column(name = "yRoleBoolGuichetier")
    private boolean roleBoolGuichetier;

	@NotNull
    @Column(name = "yRoleBoolCaissier")
    private boolean roleBoolCaissier;

	@NotNull
    @Column(name = "yRoleBoolBackOffice")
    private boolean roleBoolBackOffice;

	@NotNull
    @Column(name = "yRoleBoolClient")
    private boolean roleBoolClient;
   
    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;
    

	@JsonIgnoreProperties(value={"roles"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xUniteGestionIdFk",foreignKey=@ForeignKey(name="FK_ROLE_UNITEG"), updatable=true)
    private UniteGestionEntity uniteGestion;

    @JsonIgnoreProperties(value={"agentPais"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yAgentPaiIdFk",foreignKey=@ForeignKey(name="FK_ROLE_AGENTPAI"), updatable=true)
    private AgentEntity agentPai;

	//@JsonIgnoreProperties(value={"roles"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yCaisseIdFk",foreignKey=@ForeignKey(name="FK_ROLE_CAISSE"), updatable=true)
    private CaisseEntity caisse;

    public boolean hasRole(String expected) {
        if (expected == null) {
            return false;
        }
    
        String lowercasedExpected = expected.toLowerCase();
        boolean result;
        switch (lowercasedExpected) {
            case "client":
                result = this.isRoleBoolClient();
                break;
            case "backoffice":
                result = this.isRoleBoolBackOffice();
                break;
            case "guichetier":
                result = this.isRoleBoolGuichetier();
                break;
            case "caissier":
                result = this.isRoleBoolCaissier();
                break;
            default:
                result = false;
                break;
        }
        return result;
    }


}
