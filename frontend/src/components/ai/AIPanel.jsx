import { useEffect, useState } from 'react';
import { useSelector } from 'react-redux';
import SmartReplyChips from './SmartReplyChips';
import { smartReply } from '../../services/aiService';

// Shows below the message list: fetches smart-reply suggestions whenever the
// last message in the room changes (i.e. a new message just arrived).
// onSelectSuggestion(text) hands the chosen chip's text up to MessageInput.
const AIPanel = ({ roomId, onSelectSuggestion }) => {
  const messages = useSelector((state) => state.chat.messagesByRoom[roomId]) || [];
  const currentUserId = useSelector((state) => state.auth.user?.id);
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading] = useState(false);

  const lastMessage = messages[messages.length - 1];

  useEffect(() => {
    // Only offer smart replies for messages the current user received (not their own)
    if (!lastMessage || lastMessage.senderId === currentUserId || lastMessage.type === 'FILE') {
      setSuggestions([]);
      return;
    }

    let cancelled = false;
    setLoading(true);

    smartReply(messages.slice(-10).map((m) => ({ sender: m.senderName, content: m.content })))
      .then(({ suggestions: result }) => {
        if (!cancelled) setSuggestions(result || []);
      })
      .catch(() => {
        if (!cancelled) setSuggestions([]);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [lastMessage?.id]);

  if (!suggestions.length && !loading) return null;

  return <SmartReplyChips suggestions={suggestions} onSelect={onSelectSuggestion} loading={loading} />;
};

export default AIPanel;
