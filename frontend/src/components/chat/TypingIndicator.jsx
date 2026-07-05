import { useSelector } from 'react-redux';

const TYPING_TTL_MS = 4000; // ignore stale typing events older than this

const TypingIndicator = ({ roomId }) => {
  const typing = useSelector((state) => state.chat.typingByRoom[roomId]);

  if (!typing || !typing.isTyping) return null;
  if (Date.now() - typing.timestamp > TYPING_TTL_MS) return null;

  return (
    <div className="flex items-center gap-2 px-4 py-1.5 text-xs text-slate-500">
      <span className="flex gap-0.5">
        <span className="typing-dot w-1.5 h-1.5 rounded-full bg-slate-400 inline-block" />
        <span className="typing-dot w-1.5 h-1.5 rounded-full bg-slate-400 inline-block" />
        <span className="typing-dot w-1.5 h-1.5 rounded-full bg-slate-400 inline-block" />
      </span>
      <span>{typing.username} is typing…</span>
    </div>
  );
};

export default TypingIndicator;
