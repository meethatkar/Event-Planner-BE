package com.example.event_planner_be.services;

import com.example.event_planner_be.dto.NotificationResponse;
import com.example.event_planner_be.entitires.Notification;
import com.example.event_planner_be.entitires.User;
import com.example.event_planner_be.exceptions.BadRequestException;
import com.example.event_planner_be.exceptions.ResourceNotFoundException;
import com.example.event_planner_be.repositories.NotificationRepository;
import com.example.event_planner_be.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public void send(User user, Long eventId, String title, String message) {
        notificationRepository.save(Notification.builder()
                .user(user)
                .eventId(eventId)
                .title(title)
                .message(message)
                .isRead(false)
                .build());
    }

    public List<NotificationResponse> getUserNotifications(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public NotificationResponse markAsRead(String email, Long notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!n.getUser().getEmail().equals(email)) {
            throw new BadRequestException("Unauthorized");
        }
        n.setIsRead(true);
        return toResponse(notificationRepository.save(n));
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .eventId(n.getEventId())
                .type(n.getTitle())
                .message(n.getMessage())
                .isRead(n.getIsRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
