import { useEffect, useRef, useState, useCallback } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { useDispatch } from 'react-redux';
import { addMessage, setTyping } from '../store/chatSlice';
import { API_BASE_URL } from '../services/apiClient';

// Custom hook: connects SockJS to {API_BASE_URL}/ws, subscribes to
// /topic/room/{roomId} and /topic/typing/{roomId}, and dispatches
// incoming frames straight into Redux so any component re-renders in sync.
const useWebSocket = (roomId, token) => {
  const dispatch = useDispatch();
  const clientRef = useRef(null);
  const [connected, setConnected] = useState(false);

  useEffect(() => {
    if (!roomId || !token) return;

    const client = new Client({
      webSocketFactory: () => new SockJS(`${API_BASE_URL}/ws`),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 4000,
      onConnect: () => {
        setConnected(true);

        // Chat messages for this room
        client.subscribe(`/topic/room/${roomId}`, (msg) => {
          const message = JSON.parse(msg.body);
          dispatch(addMessage(message));
        });

        // Typing indicator for this room
        client.subscribe(`/topic/typing/${roomId}`, (msg) => {
          const data = JSON.parse(msg.body);
          dispatch(setTyping({ roomId, ...data }));
        });
      },
      onDisconnect: () => setConnected(false),
      onStompError: (frame) => {
        console.error('STOMP error:', frame.headers?.message);
      },
    });

    client.activate();
    clientRef.current = client;

    return () => {
      client.deactivate();
      clientRef.current = null;
      setConnected(false);
    };
  }, [roomId, token, dispatch]);

  // Send a chat message. `extra` lets callers attach fields the backend/message
  // model supports beyond the basics, e.g. { summary } for a transcribed voice note.
  const sendMessage = useCallback((content, type = 'TEXT', extra = {}) => {
    if (!clientRef.current?.connected) return;
    clientRef.current.publish({
      destination: '/app/chat.send',
      body: JSON.stringify({ roomId, content, type, ...extra }),
    });
  }, [roomId]);

  // Broadcast a typing event
  const sendTyping = useCallback((username, isTyping = true) => {
    if (!clientRef.current?.connected) return;
    clientRef.current.publish({
      destination: '/app/chat.typing',
      body: JSON.stringify({ roomId, username, isTyping }),
    });
  }, [roomId]);

  return { sendMessage, sendTyping, connected };
};

export default useWebSocket;
