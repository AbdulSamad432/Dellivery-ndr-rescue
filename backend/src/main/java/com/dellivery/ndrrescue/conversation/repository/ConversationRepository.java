
package com.dellivery.ndrrescue.conversation.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.conversation.entity.Conversation;
import com.dellivery.ndrrescue.conversation.entity.ConversationStatus;

public interface ConversationRepository
        extends JpaRepository<Conversation, UUID> {

    Optional<Conversation> findByBrand_IdAndId(
            UUID brandId,
            UUID conversationId
    );

    Optional<Conversation> findByNdrEvent_Id(UUID ndrEventId);

    List<Conversation> findAllByBrand_IdAndStatusOrderByUpdatedAtDesc(
            UUID brandId,
            ConversationStatus status
    );

    boolean existsByNdrEvent_Id(UUID ndrEventId);
}
