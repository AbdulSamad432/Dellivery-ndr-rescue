
package com.dellivery.ndrrescue.conversation.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.conversation.entity.Message;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    List<Message> findAllByConversation_IdOrderByCreatedAtAsc(
            UUID conversationId
    );

    boolean existsByConversation_IdAndExternalMessageId(
            UUID conversationId,
            String externalMessageId
    );
}
