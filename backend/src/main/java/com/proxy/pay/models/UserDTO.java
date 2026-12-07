package com.proxy.pay.models;

import com.sun.istack.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;



@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserDTO {
    private String userName;
    private String emailId;
    private String password;
    private String firstname;
    private String lastName;
    private String level;


    private String agent ;
    private String codeAgent ;
    private String codeInstitution ;
    private String institution ;
    private String matricule;

    private String codePieceId;
    private String numPieceId;

}
