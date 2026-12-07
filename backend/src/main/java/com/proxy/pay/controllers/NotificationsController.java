package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.NotificationEntity;

import com.proxy.pay.models.NotificationModel;

import com.proxy.pay.services.NotificationService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/notification", produces = MediaType.APPLICATION_JSON_VALUE)
public class NotificationsController extends BaseController<NotificationEntity, NotificationModel, Long> {
    @Autowired
    private NotificationService notificationService;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<NotificationEntity>> getOne(@PathVariable String name) {
        List<NotificationEntity> notif = notificationService.getAll();

        return ResponseEntity.status(HttpStatus.OK).body(notif);
    }

    @PostMapping("/notif")
    public ResponseEntity<NotificationEntity> notifier(@RequestBody NotificationEntity notif) {

        notificationService.processTask(notif);

        return ResponseEntity.status(HttpStatus.OK).body(notif);
    }

}