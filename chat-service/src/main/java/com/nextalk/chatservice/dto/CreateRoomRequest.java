package com.nextalk.chatservice.dto;

import com.nextalk.chatservice.model.Room;
import lombok.Data;

import java.util.List;

@Data
public class CreateRoomRequest {
    private String name;
    private Room.RoomType type;
    private List<String> memberIds;
}
