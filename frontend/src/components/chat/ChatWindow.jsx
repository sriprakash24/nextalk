import { useEffect, useRef, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import MessageBubble from './MessageBubble';
import MessageInput from './MessageInput';
import TypingIndicator from './TypingIndicator';
import AIPanel from '../ai/AIPanel';
import SummarizeButton from '../ai/SummarizeButton';
import useWebSocket from '../../hooks/useWebSocket';
import { getMessages, markSeen } from '../../services/chatService';
import { setMessages, markRoomRead } from '../../store/chatSlice';

const ChatWindow = () => {
  const dispatch = useDispatch();
  const activeRoomId = useSelector((state) => state.chat.activeRoomId);
  const rooms = useSelector((state) => state.chat.rooms);
  const token = useSelector((state) => state.auth.token);
  const rawMessages = useSelector((state) => state.chat.messagesByRoom[activeRoomId]);
  const messages = Array.isArray(rawMessages) ? rawMessages : [];

  const [prefillText, setPrefillText] = useState('');
  const bottomRef = useRef(null);

  const activeRoom = rooms.find((r) => r.id === activeRoomId);
  const { sendMessage, sendTyping } = useWebSocket(activeRoomId, token);

  // Load message history and mark seen whenever the active room changes
  useEffect(() => {
    if (!activeRoomId) return;

    getMessages(activeRoomId)
      .then((data) => dispatch(setMessages({ roomId: activeRoomId, messages: data })))
      .catch((err) => console.error('Failed to load messages', err));

    markSeen(activeRoomId).catch(() => {});
    dispatch(markRoomRead(activeRoomId));
  }, [activeRoomId, dispatch]);

  // Auto-scroll to the newest message
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages.length]);

  if (!activeRoomId) {
    return (
      <div className="flex-1 flex items-center justify-center text-slate-400 text-sm">
        Select a conversation from the sidebar to start chatting.
      </div>
    );
  }

  return (
    <div className="flex-1 flex flex-col h-full bg-slate-50">
      {/* Header */}
      <div className="h-16 border-b border-slate-200 bg-white flex items-center justify-between px-5 shrink-0">
        <div>
          <h2 className="font-semibold text-slate-900">{activeRoom?.name || 'Conversation'}</h2>
          <p className="text-xs text-slate-400">
            {activeRoom?.online ? 'Online' : 'Offline'}
          </p>
        </div>
        <SummarizeButton messages={messages} />
      </div>

      {/* Messages */}
      <div className="flex-1 overflow-y-auto thin-scroll py-3">
        {messages.length === 0 ? (
          <div className="h-full flex items-center justify-center text-sm text-slate-400">
            No messages yet — say hello!
          </div>
        ) : (
          messages.map((m) => <MessageBubble key={m.id} message={m} />)
        )}
        <div ref={bottomRef} />
      </div>

      <TypingIndicator roomId={activeRoomId} />
      <AIPanel roomId={activeRoomId} onSelectSuggestion={setPrefillText} />

      <MessageInput
        sendMessage={sendMessage}
        sendTyping={sendTyping}
        prefillText={prefillText}
        onPrefillConsumed={() => setPrefillText('')}
      />
    </div>
  );
};

export default ChatWindow;
