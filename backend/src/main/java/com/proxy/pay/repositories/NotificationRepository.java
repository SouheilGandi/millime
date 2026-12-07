package com.proxy.pay.repositories;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proxy.pay.entities.NotificationEntity;

// import org.springframework.data.repository.PagingAndSortingRepository;
// import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import org.springframework.transaction.annotation.*;





public interface NotificationRepository extends JpaRepository<NotificationEntity,Long> {
// public interface NotificationRepository extends PagingAndSortingRepository <NotificationEntity, Long> {
   //List<NotificationEntity> findByNotificationCode(String Code);



   @Transactional
   @Modifying
   @Query("delete from NotificationEntity u where u.notifId in ?1")
   void deleteNotificationByIds(List<Long> ids);
}