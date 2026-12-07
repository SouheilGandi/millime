package com.proxy.pay.entities;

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
@Table(name = "xStatutCom")
public class StatutComEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xStatutComId")
	private Long statutComId;

	/** code*/
	@NotNull
	@Column(name = "xStatutComCode",length=8,unique=true)
	private String statutComCode;

	/** designation */
	@NotNull
	@Column(name = "xStatutComDsg",length=64)
	private String statutComDsg;
	
	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;
      
	@OneToMany(mappedBy = "statutCom",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<ComEntity> coms;
}
