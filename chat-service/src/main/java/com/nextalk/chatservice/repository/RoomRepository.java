package com.nextalk.chatservice.repository;

import com.nextalk.chatservice.model.Room;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface RoomRepository extends MongoRepository<Room, String> {

    List<Room> findByMemberIdsContainingOrderByLastMessageAtDesc(String userId);
}
