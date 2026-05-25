package com.iset.gestion_projet.repository;

import com.iset.gestion_projet.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByTicketIdOrderBySentAtAsc(Long ticketId);
}