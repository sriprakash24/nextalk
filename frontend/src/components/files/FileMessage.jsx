const IMAGE_TYPES = ['image/png', 'image/jpeg', 'image/jpg', 'image/gif', 'image/webp'];

const formatBytes = (bytes) => {
  if (!bytes) return '';
  const kb = bytes / 1024;
  if (kb < 1024) return `${kb.toFixed(0)} KB`;
  return `${(kb / 1024).toFixed(1)} MB`;
};

// file = { url, filename, contentType, size }
const FileMessage = ({ file }) => {
  const isImage = IMAGE_TYPES.includes(file.contentType);

  if (isImage) {
    return (
      <a href={file.url} target="_blank" rel="noopener noreferrer" className="block max-w-xs">
        <img
          src={file.url}
          alt={file.filename}
          className="rounded-lg border border-slate-200 max-h-64 object-cover"
        />
      </a>
    );
  }

  return (
    <a
      href={file.url}
      download={file.filename}
      target="_blank"
      rel="noopener noreferrer"
      className="flex items-center gap-3 bg-white border border-slate-200 rounded-lg px-3 py-2 max-w-xs hover:bg-slate-50 transition-colors"
    >
      <div className="w-9 h-9 rounded-md bg-brand-50 text-brand-600 flex items-center justify-center text-xs font-bold shrink-0">
        FILE
      </div>
      <div className="min-w-0">
        <p className="text-sm font-medium text-slate-800 truncate">{file.filename}</p>
        <p className="text-xs text-slate-400">{formatBytes(file.size)} · Download</p>
      </div>
    </a>
  );
};

export default FileMessage;
