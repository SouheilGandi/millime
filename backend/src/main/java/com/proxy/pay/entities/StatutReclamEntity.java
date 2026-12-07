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
@Table(name = "xStatutReclam")
public class StatutReclamEntity implements Serializable {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    /** The id. */
    @Column(name = "xStatutReclamId")
    private Long statutReclamId;

    /** code*/
    @NotNull
    @Column(name = "xStatutReclamCode",length=8,unique=true)
    private String statutReclamCode;

    /** designation */
    @NotNull
    @Column(name = "xStatutReclamDsg",length=64)
    private String statutReclamDsg;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;

    @OneToMany(mappedBy = "statutReclam",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<ReclamEntity> reclams;
}
