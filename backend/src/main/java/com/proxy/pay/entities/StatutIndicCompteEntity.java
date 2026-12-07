package com.proxy.pay.entities;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "xStatutIndicCompte",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "xStatutIndicCompteCode")
        }
)
public class StatutIndicCompteEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "xStatutIndicCompteId")
    private Long statutIndicCompteId;

    @NotNull
    @Column(name = "xStatutIndicCompteCode", length = 8, nullable = false)
    private String statutIndicCompteCode;

    @NotNull
    @Column(name = "xStatutIndicCompteDsg", length = 64, nullable = false)
    private String statutIndicCompteDsg;

    @Column(name = "SysUser", length = 32)
    private String sysUser;

    @Column(name = "SysAction", length = 32)
    private String sysAction;

    @Column(name = "SysAdresseIp", length = 32)
    private String sysAdresseIp;

    @Column(name = "SysDate")
    private LocalDate sysDate;
}
