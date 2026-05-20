package com.bloodbank.dto;

import com.bloodbank.entity.Notification;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDTO {
    private Long id;
    private String title;
    private String message;
    private Notification.NotificationStatus status;
    private Notification.NotificationType type;
    private LocalDateTime createdAt;
}
