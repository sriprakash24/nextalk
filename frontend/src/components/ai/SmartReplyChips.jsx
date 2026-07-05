// suggestions: string[] (up to 3), onSelect(text) fills MessageInput
const SmartReplyChips = ({ suggestions, onSelect, loading }) => {
  if (loading) {
    return (
      <div className="flex gap-2 px-4 pb-2">
        {[0, 1, 2].map((i) => (
          <div key={i} className="h-7 w-24 rounded-full bg-slate-200 animate-pulse" />
        ))}
      </div>
    );
  }

  if (!suggestions?.length) return null;

  return (
    <div className="flex flex-wrap gap-2 px-4 pb-2">
      {suggestions.map((text, i) => (
        <button
          key={i}
          type="button"
          onClick={() => onSelect(text)}
          className="text-xs font-medium bg-brand-50 text-brand-700 hover:bg-brand-100 border border-brand-100 rounded-full px-3 py-1.5 transition-colors"
        >
          {text}
        </button>
      ))}
    </div>
  );
};

export default SmartReplyChips;
