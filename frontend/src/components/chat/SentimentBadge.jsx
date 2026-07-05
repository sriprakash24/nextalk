const CONFIG = {
  POSITIVE: { label: 'Positive', className: 'bg-green-100 text-green-700' },
  NEUTRAL: { label: 'Neutral', className: 'bg-slate-200 text-slate-600' },
  FRUSTRATED: { label: 'Frustrated', className: 'bg-red-100 text-red-700' },
};

const SentimentBadge = ({ sentiment }) => {
  if (!sentiment) return null;
  const config = CONFIG[sentiment] || CONFIG.NEUTRAL;

  return (
    <span
      className={`inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-medium ${config.className}`}
      title={`AI-detected sentiment: ${config.label}`}
    >
      {config.label}
    </span>
  );
};

export default SentimentBadge;
