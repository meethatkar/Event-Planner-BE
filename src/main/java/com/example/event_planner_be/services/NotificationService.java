package com.example.event_planner_be.services;

import com.example.event_planner_be.entitires.Notification;
import com.example.event_planner_be.entitires.User;
import com.example.event_planner_be.repositories.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void send(User user, Long eventId, String title, String message) {
        notificationRepository.save(Notification.builder()
                .user(user)
                .eventId(eventId)
                .title(title)
                .message(message)
                .isRead(false)
                .build());
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
