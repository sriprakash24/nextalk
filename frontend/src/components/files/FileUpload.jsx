import { useRef, useState } from 'react';
import { uploadFile } from '../../services/fileService';

// Renders a paperclip button. Once a file is picked, it uploads immediately
// and previews progress; on success it calls onUploaded(fileMeta) so the
// parent (MessageInput) can send a FILE-type chat message referencing it.
const FileUpload = ({ onUploaded, disabled }) => {
  const inputRef = useRef(null);
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [pendingName, setPendingName] = useState('');
  const [error, setError] = useState('');

  const handlePick = () => inputRef.current?.click();

  const handleChange = async (e) => {
    const file = e.target.files?.[0];
    e.target.value = ''; // allow picking the same file again later
    if (!file) return;

    setError('');
    setPendingName(file.name);
    setUploading(true);
    setProgress(0);

    try {
      const meta = await uploadFile(file, setProgress);
      onUploaded?.(meta);
    } catch (err) {
      setError('Upload failed. Try again.');
    } finally {
      setUploading(false);
      setPendingName('');
    }
  };

  return (
    <div className="flex items-center">
      <input
        ref={inputRef}
        type="file"
        className="hidden"
        onChange={handleChange}
        disabled={disabled || uploading}
      />
      <button
        type="button"
        onClick={handlePick}
        disabled={disabled || uploading}
        title="Attach a file"
        className="w-9 h-9 rounded-full flex items-center justify-center text-slate-500 hover:bg-slate-100 disabled:opacity-50 transition-colors"
      >
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" className="w-5 h-5">
          <path strokeLinecap="round" strokeLinejoin="round" d="M18.375 12.739l-7.693 7.693a4.5 4.5 0 01-6.364-6.364l10.94-10.94A3 3 0 1119.5 7.372L8.552 18.32m.009-.01l-.01.01m5.699-9.941l-7.81 7.81a1.5 1.5 0 002.112 2.13" />
        </svg>
      </button>

      {uploading && (
        <span className="text-xs text-slate-500 ml-1 max-w-[8rem] truncate">
          Uploading {pendingName}… {progress}%
        </span>
      )}
      {error && <span className="text-xs text-red-500 ml-1">{error}</span>}
    </div>
  );
};

export default FileUpload;
