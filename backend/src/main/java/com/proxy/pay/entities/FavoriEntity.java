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
@Table(name = "yFavori",
uniqueConstraints={
@UniqueConstraint(name="UK_FAV",   
columnNames={   
                "xFacturierCritereIdFK",
                "yCompteIdFk",
				"yFavoriReference"
                }
            )}
)
public class FavoriEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "yFavoriId")
	private Long favoriId;

	@NotNull
	@Column(name = "xFavoriNom",length=64,unique = true)
	private String favoriNom;

	@NotNull
	@Column(name = "yFavoriReference",length=32)
	private String favoriReference;

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xFacturierCritereIdFk")
    private FacturierCritereEntity facturierCritere ;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yCompteIdFk")
    private CompteEntity compte;

	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;     	
}  