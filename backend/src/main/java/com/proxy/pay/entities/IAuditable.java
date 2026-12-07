package com.proxy.pay.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface IAuditable {

    //Object getId();

    void setSysUser(String sysUser);
    void setSysAction(String sysAction);
    void setSysAdresseIp(String sysAdresseIp);
    void setSysDate(LocalDateTime localDate);

    String getSysAdresseIp();

}