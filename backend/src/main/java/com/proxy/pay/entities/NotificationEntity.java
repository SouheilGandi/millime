package com.proxy.pay.entities;

import java.io.File;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yNotification")
public class NotificationEntity implements Serializable{
    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "yNotificationId")
	private Long notifId;

    @Column(name = "yNotificationMethode")
    String methode ;

    @Column(name = "yNotificationDestinataire")
    String destinataire;

    @Column(name = "yNotificationSource")
    String source;
    //Integer code;
    @Column(name = "yNotificationSujet")
    String subject;
    
    @Column(name = "yNotificationMessage")
    String message;

    @Column(name = "yNotificationDate")
    LocalDateTime notifDate;

    @Column(name = "yNotificationLue")
    boolean lue;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;
      

    @Transient
    List<File> attachments;
}
