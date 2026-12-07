package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class Activity.
 * 
 * @author brz
 */

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xStatutCaisse")
public class StatutCaisseEntity implements Serializable {

	
	@Id
	@Column(name = "xStatutCaisseId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long statutCaisseId;

	@NotNull
	@Column(name = "xStatutCaisseCode",length=8,unique=true)
	private String statutCaisseCode;

	@NotNull
	@Column(name = "xStatutCaisseDsg",length=64)
	private String statutCaisseDsg;


	@Column(name = "xStatutCaisseBoolVerrou")
	private Character statutCaisseBoolVerrou;

	@Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;

	
    @OneToMany(mappedBy = "statutCaisse",fetch = FetchType.LAZY)
	@JsonIgnore

    private List<CaisseEntity> caisses;
}
	
