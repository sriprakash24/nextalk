import apiClient from './apiClient';

// GET /api/rooms -> [{ id, name, participants, unreadCount, lastMessage }]
export const getRooms = async () => {
  const { data } = await apiClient.get('/api/rooms');
  return data;
};

// POST /api/rooms -> { id, name, ... }
export const createRoom = async (name, participantIds = []) => {
  const { data } = await apiClient.post('/api/rooms', { name, participantIds });
  return data;
};

// GET /api/rooms/{roomId}/messages -> [{ id, senderId, senderName, content, sentiment, timestamp, seen }]
export const getMessages = async (roomId) => {
  const { data } = await apiClient.get(`/api/rooms/${roomId}/messages`);
  return data;
};

// POST /api/rooms/{roomId}/seen -> marks all messages in a room as seen by the current user.
// Best-effort: opts out of the global 401 auto-logout since this is a background call the
// caller already ignores failures from (see ChatWindow's markSeen(...).catch(() => {})).
export const markSeen = async (roomId) => {
  const { data } = await apiClient.post(
    `/api/rooms/${roomId}/seen`,
    {},
    { skipAuthRedirect: true }
  );
  return data;
};

export default { getRooms, createRoom, getMessages, markSeen };
