import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  rooms: [],           // [{ id, name, lastMessage, unreadCount, ... }]
  activeRoomId: null,
  messagesByRoom: {},  // { [roomId]: [messages] }
  typingByRoom: {},     // { [roomId]: { username, isTyping, timestamp } }
  onlineUsers: [],      // [{ id, username }]
};

// Some backends serialize a paginated response as { content: [...], totalPages, ... }
// (e.g. Spring Data's Page<T>) instead of a bare array. Normalize here so every
// consumer of messagesByRoom[roomId] can safely assume it's always an array.
const toMessageArray = (data) => {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.content)) return data.content;
  return [];
};

const chatSlice = createSlice({
  name: 'chat',
  initialState,
  reducers: {
    setRooms: (state, action) => {
      state.rooms = Array.isArray(action.payload) ? action.payload : (action.payload?.content || []);
    },
    addRoom: (state, action) => {
      state.rooms.unshift(action.payload);
    },
    setActiveRoom: (state, action) => {
      state.activeRoomId = action.payload;
    },
    setMessages: (state, action) => {
      const { roomId, messages } = action.payload;
      state.messagesByRoom[roomId] = toMessageArray(messages);
    },
    // Called by useWebSocket whenever a STOMP frame arrives on /topic/room/{roomId}
    addMessage: (state, action) => {
      const message = action.payload;
      const roomId = message.roomId;
      if (!state.messagesByRoom[roomId]) {
        state.messagesByRoom[roomId] = [];
      }
      state.messagesByRoom[roomId].push(message);

      // Update the room's last message preview in the sidebar
      const room = state.rooms.find((r) => r.id === roomId);
      if (room) {
        room.lastMessage = message.content;
        room.lastMessageAt = message.timestamp;
        if (roomId !== state.activeRoomId) {
          room.unreadCount = (room.unreadCount || 0) + 1;
        }
      }
    },
    markRoomRead: (state, action) => {
      const roomId = action.payload;
      const room = state.rooms.find((r) => r.id === roomId);
      if (room) room.unreadCount = 0;
    },
    // Called by useWebSocket on /topic/typing/{roomId}
    setTyping: (state, action) => {
      const { roomId, username, isTyping } = action.payload;
      state.typingByRoom[roomId] = { username, isTyping, timestamp: Date.now() };
    },
    setOnlineUsers: (state, action) => {
      state.onlineUsers = action.payload;
    },
  },
});

export const {
  setRooms,
  addRoom,
  setActiveRoom,
  setMessages,
  addMessage,
  markRoomRead,
  setTyping,
  setOnlineUsers,
} = chatSlice.actions;

export default chatSlice.reducer;
