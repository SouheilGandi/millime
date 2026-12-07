package com.proxy.pay.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xTypeOpSwitchPai")
public class TypeOpSwitchEntity implements Serializable {

    // switch
	// typeOp
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "xTypeOpSwitchPaiId")
	private Long typeOpSwitchId;


	@NotNull
	@Column(name = "xTypeOpSwitchPaiCode", length = 32, unique = true)///8
	private String typeOpSwitchPaiCode;


    @Column(name = "xTypeOpSwitchPaiSmtApiCode", length = 32, unique = true)///8
    private String typeOpSwitchPaiSmtApiCode;

    @Column(name = "xTypeOpSwitchPaiSibtelCode", length = 32, unique = true)///8
    private String typeOpSwitchPaiSibtelCode;
    @NotNull
    @Column(name = "xTypeOpSwitchPaiClearingCode", length = 32, unique = true)///8
    private String typeOpSwitchPaiClearingCode;

    @NotNull
	@Column(name = "xTypeOpSwitchPaiDsg", length = 64)
	private String typeOpSwitchPaiDsg;


    //@JsonIgnoreProperties(value = { "personesp" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xSwitchPaiIdFk", foreignKey = @ForeignKey(name = "FK_TYPEOPSWITCH_SWITCHPAI"))
    private SwitchEntity switchPai;


    @OneToMany(mappedBy = "typeOpSwitch", cascade = CascadeType.ALL)
    @JsonIgnoreProperties(value = {"typeOpSwitch"})
    private List<TypeOpEntity> typeOps;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;

}
