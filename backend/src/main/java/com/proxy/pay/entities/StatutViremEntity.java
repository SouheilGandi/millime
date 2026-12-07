package com.proxy.pay.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.persistence.*;
import java.io.Serializable;

import lombok.*;
import jakarta.validation.constraints.NotNull;

/**
 * The Class StatutViremEntity.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xStatutVirem")

public class StatutViremEntity implements Serializable,IAuditable {

    @Id
    @Column(name = "xStatutViremId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long statutViremId;

    // @Override
    // public Object getId() {
    //     return statutViremId;
    // }

    @NotNull
    @Column(name = "xStatutViremCode", length = 8, unique = true)
    private String statutViremCode;

    @NonNull
    @Column(name = "xStatutViremDsg", length = 64)
    private String statutViremDsg;

    @JsonIgnoreProperties(value = { "statutVirem", "compte" }, allowSetters = true, allowGetters = false)
    @OneToMany(mappedBy = "statutVirem", fetch = FetchType.LAZY)
    private List<ViremEntity> virems;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate")
    private LocalDateTime SysDate;



}
