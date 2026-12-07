package com.proxy.pay.helpers;




import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.proxy.pay.entities.IAuditable;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.exception.MimException;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@Aspect
@Component
public class AOPJournal {

    @PersistenceContext
    private EntityManager entityManager;

    @AfterThrowing(pointcut = "execution(* com.proxy.pay..*(..))", throwing = "e")
    public void logAfterThrowing(Exception e) {
        StackTraceElement element = e.getStackTrace()[0];
        log.error("AOP after throwing exception in {} at line {}: {}", 
                  element.getFileName(), 
                  element.getLineNumber(), 
                  (e instanceof MimException)? e.getMessage():e.toString());
    }
    



 private static final ConcurrentHashMap<Long, Boolean> threadExecutionMap = new ConcurrentHashMap<>();

    @Before("execution(* com.proxy.pay.repositories..*.save(..)) && args(entity)")
    public void beforeInsertOrUpdate(JoinPoint joinPoint, Object entity) throws MimException {
        Long threadId = Thread.currentThread().getId();
        if (threadExecutionMap.getOrDefault(threadId, false)) {
            return; // Prevent recursion
        }

        try {
            threadExecutionMap.put(threadId, true);
            handleAuditableEntity(entity);
        } finally {
            threadExecutionMap.remove(threadId); // Clean up
        }
    }

    private void handleAuditableEntity(Object entity) throws MimException {
        if (entity instanceof IAuditable) {
            IAuditable auditable = (IAuditable) entity;

            try {
                RoleEntity operateur = Mim.getRole(entityManager);
                if (operateur != null) {
                    String currentUser = operateur.getRoleMatricule();
                    auditable.setSysUser(currentUser);
                }
            } catch (MimException mimEx) {
                log.warn(mimEx.getMessage());
            } catch (Exception ex) {
                log.warn(ex.getMessage());
            }

            String ipAddress = getClientIpAddress(auditable.getSysAdresseIp());
            auditable.setSysAction("INSERT");
            auditable.setSysAdresseIp(ipAddress);
            auditable.setSysDate(LocalDateTime.now());
        }
    }













    // @Before("execution(* com.proxy.pay.repositories..*.*(..)) && args(entity)")
    // public void beforeInsertOrUpdate(JoinPoint joinPoint, Object entity) throws MimException {
    //     if (entity instanceof IAuditable) {
    //         IAuditable auditable = (IAuditable) entity;
     

    //         try{
    //             RoleEntity operateur = Mim.getRole(entityManager);
    //             if (operateur!=null){
    //                 String currentUser = operateur.getRoleMatricule();
    //                 auditable.setSysUser(currentUser);
    //             }

    //         }catch(MimException mimEx){
    //             log.warn(mimEx.getMessage() );
    //         }
    //         catch ( Exception ex){
    //             log.warn(ex.getMessage() );
 
    //         }
    //         String ipAddress =   getClientIpAddress(auditable.getSysAdresseIp());  // Call the

    //         auditable.setSysAction("INSERT");
    //         auditable.setSysAdresseIp(ipAddress);
    //         auditable.setSysDate(LocalDateTime.now());
    //     }
    // }



    @Before("execution(* com.proxy.pay.services.BaseService+.create(..)) && args(entity)")
    public void beforeInsert(JoinPoint joinPoint, Object entity) throws MimException {
        if (entity instanceof IAuditable) {
            IAuditable auditable = (IAuditable) entity;
           

            try{
                RoleEntity operateur = Mim.getRole(entityManager);
                if (operateur!=null){
                    String currentUser = operateur.getRoleMatricule();
                    auditable.setSysUser(currentUser);
                }

            }catch(MimException mimEx){
                log.warn(mimEx.getMessage() );
            }
            String ipAddress =   getClientIpAddress();  // Call the

            auditable.setSysAction("INSERT");
            auditable.setSysAdresseIp(ipAddress);
            auditable.setSysDate(LocalDateTime.now());
        }
    }

    @Before("execution(* com.proxy.pay.services.BaseService+.update(..)) && args(id,entity)")
    public void beforeUpdate(JoinPoint joinPoint,Long id, Object entity) throws MimException {
        if (entity instanceof IAuditable) {
            IAuditable auditable = (IAuditable) entity;
            if (!entityManager.contains(entity)) {
                entity = entityManager.merge(entity);
            }

            try{
                RoleEntity operateur = Mim.getRole(entityManager);
                if (operateur!=null){
                    String currentUser = operateur.getRoleMatricule();
                    auditable.setSysUser(currentUser);
                }

            }catch(MimException mimEx){
                log.warn(mimEx.getMessage() );
            }
            String ipAddress =   getClientIpAddress();  // Call the

            auditable.setSysAction("UPDATE");
            auditable.setSysAdresseIp(ipAddress);
            auditable.setSysDate(LocalDateTime.now());
        }
    }

    public String getClientIpAddress() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        
        if (requestAttributes == null) {
            // Return a default value if no request attributes are available (e.g., in non-web contexts)
            return "unknown";
        }

        HttpServletRequest request = requestAttributes.getRequest();
        String ipAddress = request.getHeader("X-Forwarded-For");

        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }

        return ipAddress;
    }
    public String getClientIpAddress(String previous) {
       
        String ipAddress = getClientIpAddress();

        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) 
            return previous;

        return ipAddress;

    }


}
