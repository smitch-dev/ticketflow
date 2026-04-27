package com.boaz.study.notificationservice.controllers;

import com.boaz.study.notificationservice.entities.Notification;
import com.boaz.study.notificationservice.repositories.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;

    @GetMapping("/history")
    public List<Notification> getHistory() {
        return notificationRepository.findAll();
    }
}