import apiClient from './apiClient';

// POST /api/ai/summarize -> { summary }
export const summarize = async (text) => {
  const { data } = await apiClient.post('/api/ai/summarize', { text });
  return data;
};

// POST /api/ai/sentiment -> { sentiment: 'POSITIVE' | 'NEUTRAL' | 'FRUSTRATED' }
export const sentiment = async (text) => {
  const { data } = await apiClient.post('/api/ai/sentiment', { text });
  return data;
};

// POST /api/ai/smartreply -> { suggestions: [string, string, string] }
export const smartReply = async (messages) => {
  const { data } = await apiClient.post('/api/ai/smartreply', { messages });
  return data;
};

// POST /api/ai/translate -> { translatedText }
export const translate = async (text, targetLanguage) => {
  const { data } = await apiClient.post('/api/ai/translate', { text, targetLanguage });
  return data;
};

// POST /api/ai/transcribe (multipart/form-data) -> { transcript, summary | null }
export const transcribe = async (audioBlob, filename = 'voice-note.webm') => {
  const formData = new FormData();
  formData.append('file', audioBlob, filename);
  const { data } = await apiClient.post('/api/ai/transcribe', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
  return data;
};

export default { summarize, sentiment, smartReply, translate, transcribe };
