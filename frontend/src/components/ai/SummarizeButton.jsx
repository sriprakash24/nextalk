import { useState } from 'react';
import { summarize } from '../../services/aiService';

// messages: array of chat messages in the active room, used to build the text to summarize
const SummarizeButton = ({ messages }) => {
  const [open, setOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const [summary, setSummary] = useState('');
  const [error, setError] = useState('');

  const handleClick = async () => {
    setOpen(true);
    setLoading(true);
    setError('');
    try {
      const text = messages
        .slice(-30) // last 30 messages is plenty of context for a summary
        .filter((m) => m.type !== 'FILE')
        .map((m) => `${m.senderName}: ${m.content}`)
        .join('\n');

      const { summary: result } = await summarize(text);
      setSummary(result);
    } catch (err) {
      setError('Could not summarize this conversation right now.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <button
        type="button"
        onClick={handleClick}
        className="flex items-center gap-1.5 text-xs font-medium text-slate-600 hover:text-brand-700 bg-white hover:bg-brand-50 border border-slate-200 rounded-full px-3 py-1.5 transition-colors"
      >
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" className="w-3.5 h-3.5">
          <path strokeLinecap="round" strokeLinejoin="round" d="M9.813 15.904L9 18.75l-.813-2.846a4.5 4.5 0 00-3.09-3.09L2.25 12l2.846-.813a4.5 4.5 0 003.09-3.09L9 5.25l.813 2.846a4.5 4.5 0 003.09 3.09L15.75 12l-2.846.813a4.5 4.5 0 00-3.09 3.09z" />
        </svg>
        Summarize with AI
      </button>

      {open && (
        <div className="fixed inset-0 bg-slate-900/40 flex items-center justify-center z-50 px-4">
          <div className="bg-white rounded-xl shadow-xl max-w-md w-full p-5">
            <div className="flex items-center justify-between mb-3">
              <h3 className="font-semibold text-slate-900">Conversation summary</h3>
              <button onClick={() => setOpen(false)} className="text-slate-400 hover:text-slate-600">
                ✕
              </button>
            </div>

            {loading ? (
              <div className="space-y-2">
                <div className="h-3 bg-slate-200 rounded animate-pulse" />
                <div className="h-3 bg-slate-200 rounded animate-pulse w-5/6" />
                <div className="h-3 bg-slate-200 rounded animate-pulse w-2/3" />
              </div>
            ) : error ? (
              <p className="text-sm text-red-600">{error}</p>
            ) : (
              <p className="text-sm text-slate-700 leading-relaxed">{summary}</p>
            )}

            <button
              onClick={() => setOpen(false)}
              className="mt-4 w-full bg-slate-100 hover:bg-slate-200 text-slate-700 text-sm font-medium rounded-lg py-2 transition-colors"
            >
              Close
            </button>
          </div>
        </div>
      )}
    </>
  );
};

export default SummarizeButton;
