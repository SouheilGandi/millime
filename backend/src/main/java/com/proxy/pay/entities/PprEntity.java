package com.proxy.pay.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

// zPprDate Varchar2(8)
// zPprCode Varchar2(6)
// zPprBoolRpr Varchar2(3)

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "zPpr", uniqueConstraints = @UniqueConstraint(name = "UK_PPR_UNIQUE_CODE", columnNames = "zPprCode"))

public class PprEntity implements Serializable,IAuditable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "zPprId")
	private Long pprId;

    @Column(name = "zPprDate" )
	private LocalDate pprDate;

	@NotNull
	@Column(name = "zPprCode",length=6)
	private String pprCode;

	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDateTime SysDate;
      	
}
