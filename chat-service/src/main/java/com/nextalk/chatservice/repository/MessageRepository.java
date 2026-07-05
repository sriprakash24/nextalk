package com.nextalk.chatservice.repository;

import com.nextalk.chatservice.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MessageRepository extends MongoRepository<Message, String> {

    Page<Message> findByRoomIdOrderByCreatedAtDesc(String roomId, Pageable pageable);
}
