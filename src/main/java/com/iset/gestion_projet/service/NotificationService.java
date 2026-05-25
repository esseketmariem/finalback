package com.iset.gestion_projet.service;

import com.iset.gestion_projet.DTOS.NotificationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Push a real-time notification to a specific user.
     * @param targetUserId  the user who should receive the notification
     * @param notification  the payload
     */
    public void notifyUser(Long targetUserId, NotificationDTO notification) {
        messagingTemplate.convertAndSend(
                "/topic/notifications/" + targetUserId,
                notification
        );
    }
}