import { useSelector } from 'react-redux';
import SentimentBadge from './SentimentBadge';
import FileMessage from '../files/FileMessage';

const formatTime = (timestamp) => {
  if (!timestamp) return '';
  const d = new Date(timestamp);
  return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
};

// Seen/delivered tick icon, WhatsApp-style
const StatusTicks = ({ seen, delivered }) => {
  const colorClass = seen ? 'text-brand-500' : 'text-slate-400';
  return (
    <svg viewBox="0 0 16 12" className={`w-4 h-3 ${colorClass}`} fill="none">
      <path d="M1 6L4.5 9.5L10 2" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round" />
      {(seen || delivered) && (
        <path d="M5.5 6L9 9.5L14.5 2" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round" />
      )}
    </svg>
  );
};

// message = { id, senderId, senderName, content, type, sentiment, timestamp, seen, delivered, file, summary }
//
// For FILE messages, content is the JSON-encoded { url, filename, contentType, size } from
// file-service (see MessageInput -> FileUpload). Some backends may parse this server-side and
// attach it as message.file directly; if not, we parse it here so rendering works either way.
const getFileMeta = (message) => {
  if (message.type !== 'FILE') return null;
  if (message.file) return message.file;
  try {
    return JSON.parse(message.content);
  } catch {
    return null;
  }
};

const MessageBubble = ({ message }) => {
  const currentUserId = useSelector((state) => state.auth.user?.id);
  const isMine = message.senderId === currentUserId;
  const fileMeta = getFileMeta(message);

  return (
    <div className={`flex ${isMine ? 'justify-end' : 'justify-start'} px-4 py-1`}>
      <div className={`max-w-[70%] ${isMine ? 'items-end' : 'items-start'} flex flex-col gap-1`}>
        {!isMine && (
          <span className="text-xs font-medium text-slate-500 px-1">{message.senderName}</span>
        )}

        <div
          className={`rounded-2xl px-4 py-2 shadow-bubble text-sm leading-relaxed ${
            isMine
              ? 'bg-brand-600 text-white rounded-br-sm'
              : 'bg-white text-slate-800 border border-slate-200 rounded-bl-sm'
          }`}
        >
          {message.type === 'FILE' && fileMeta ? (
            <FileMessage file={fileMeta} />
          ) : (
            <p className="whitespace-pre-wrap break-words">{message.content}</p>
          )}

          {message.summary && (
            <p className={`mt-1.5 pt-1.5 border-t text-xs italic ${isMine ? 'border-white/25 text-brand-50' : 'border-slate-200 text-slate-500'}`}>
              Summary: {message.summary}
            </p>
          )}
        </div>

        <div className={`flex items-center gap-1.5 px-1 ${isMine ? 'flex-row-reverse' : ''}`}>
          <span className="text-[11px] text-slate-400">{formatTime(message.timestamp)}</span>
          {!isMine && <SentimentBadge sentiment={message.sentiment} />}
          {isMine && <StatusTicks seen={message.seen} delivered={message.delivered} />}
        </div>
      </div>
    </div>
  );
};

export default MessageBubble;
