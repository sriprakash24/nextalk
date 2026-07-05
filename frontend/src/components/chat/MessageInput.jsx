import { useRef, useState, useCallback, useEffect } from 'react';
import { useSelector } from 'react-redux';
import FileUpload from '../files/FileUpload';
import { transcribe } from '../../services/aiService';

const TYPING_DEBOUNCE_MS = 1500;

// sendMessage(content, type) and sendTyping(username) come from useWebSocket,
// wired up by the parent ChatWindow.
const MessageInput = ({ sendMessage, sendTyping, prefillText, onPrefillConsumed }) => {
  const [text, setText] = useState(prefillText || '');
  const [recording, setRecording] = useState(false);
  const [transcribing, setTranscribing] = useState(false);

  const username = useSelector((state) => state.auth.user?.username);
  const typingTimeoutRef = useRef(null);
  const mediaRecorderRef = useRef(null);
  const audioChunksRef = useRef([]);

  // Sync external "use this smart reply" prefill from AIPanel
  useEffect(() => {
    if (prefillText) {
      setText(prefillText);
      onPrefillConsumed?.();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [prefillText]);

  const handleChange = (e) => {
    setText(e.target.value);
    sendTyping?.(username, true);

    clearTimeout(typingTimeoutRef.current);
    typingTimeoutRef.current = setTimeout(() => {
      sendTyping?.(username, false);
    }, TYPING_DEBOUNCE_MS);
  };

  const handleSend = (e) => {
    e?.preventDefault();
    const trimmed = text.trim();
    if (!trimmed) return;
    sendMessage(trimmed, 'TEXT');
    setText('');
    sendTyping?.(username, false);
  };

  const handleFileUploaded = (fileMeta) => {
    // File is already stored by file-service; send a FILE-type chat message referencing it
    sendMessage(JSON.stringify(fileMeta), 'FILE');
  };

  // --- Voice note recording (Module 7b: Whisper transcription) ---
  const startRecording = useCallback(async () => {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const recorder = new MediaRecorder(stream);
      audioChunksRef.current = [];

      recorder.ondataavailable = (e) => {
        if (e.data.size > 0) audioChunksRef.current.push(e.data);
      };

      recorder.onstop = async () => {
        stream.getTracks().forEach((track) => track.stop());
        const blob = new Blob(audioChunksRef.current, { type: 'audio/webm' });
        setTranscribing(true);
        try {
          const { transcript, summary } = await transcribe(blob, 'voice-note.webm');
          // Single message: transcript as content, summary (if any) riding along as an
          // extra field. MessageBubble already renders message.summary inline.
          sendMessage(transcript, 'VOICE', summary ? { summary } : {});
        } catch (err) {
          console.error('Transcription failed', err);
        } finally {
          setTranscribing(false);
        }
      };

      recorder.start();
      mediaRecorderRef.current = recorder;
      setRecording(true);
    } catch (err) {
      console.error('Microphone permission denied or unavailable', err);
    }
  }, [sendMessage]);

  const stopRecording = () => {
    mediaRecorderRef.current?.stop();
    setRecording(false);
  };

  return (
    <form onSubmit={handleSend} className="border-t border-slate-200 bg-white px-3 py-3 flex items-center gap-2">
      <FileUpload onUploaded={handleFileUploaded} disabled={recording || transcribing} />

      <button
        type="button"
        onClick={recording ? stopRecording : startRecording}
        disabled={transcribing}
        title={recording ? 'Stop recording' : 'Record a voice note'}
        className={`w-9 h-9 rounded-full flex items-center justify-center transition-colors shrink-0 ${
          recording ? 'bg-red-500 text-white animate-pulse' : 'text-slate-500 hover:bg-slate-100'
        }`}
      >
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" className="w-5 h-5">
          <path strokeLinecap="round" strokeLinejoin="round" d="M12 18.75a6 6 0 006-6v-1.5m-6 7.5a6 6 0 01-6-6v-1.5m6 7.5v3.75m-3.75 0h7.5M12 15.75a3 3 0 01-3-3V4.5a3 3 0 116 0v8.25a3 3 0 01-3 3z" />
        </svg>
      </button>

      <input
        type="text"
        value={text}
        onChange={handleChange}
        placeholder={transcribing ? 'Transcribing voice note…' : 'Type a message…'}
        disabled={recording || transcribing}
        className="flex-1 rounded-full border border-slate-300 px-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-500 focus:border-brand-500 disabled:bg-slate-50"
      />

      <button
        type="submit"
        disabled={!text.trim() || recording || transcribing}
        className="w-9 h-9 rounded-full bg-brand-600 hover:bg-brand-700 disabled:opacity-40 text-white flex items-center justify-center transition-colors shrink-0"
        title="Send"
      >
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" className="w-4 h-4 translate-x-[1px]">
          <path d="M3.4 20.6l17.45-8.3a1 1 0 000-1.8L3.4 2.2a1 1 0 00-1.4 1.06L4.2 11 2 18.74a1 1 0 001.4 1.06z" />
        </svg>
      </button>
    </form>
  );
};

export default MessageInput;
