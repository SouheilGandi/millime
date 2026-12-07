package com.proxy.pay.services;

import com.proxy.pay.entities.NotificationEntity;
import com.proxy.pay.models.NotificationModel;

public interface NotificationService extends BaseService<NotificationEntity, NotificationModel, Long> {
  public void notifierBySMS(NotificationEntity notif,boolean... save);

  public void notifierByEmail(NotificationEntity notif,boolean... save);

  public void process(NotificationEntity notif,boolean... save);

  public void processTask(NotificationEntity notif,boolean... save);

  public void notifierByMQTT(NotificationEntity notif ) ;

}
