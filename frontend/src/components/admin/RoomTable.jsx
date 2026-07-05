import { useEffect, useState } from 'react';
import apiClient from '../../services/apiClient';

const RoomTable = () => {
  const [rooms, setRooms] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [archivingId, setArchivingId] = useState(null);

  const loadRooms = async () => {
    setLoading(true);
    setError('');
    try {
      // GET /api/admin/rooms -> [{ id, name, memberCount, archived }]
      const { data } = await apiClient.get('/api/admin/rooms');
      setRooms(data);
    } catch (err) {
      setError('Could not load rooms.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRooms();
  }, []);

  const handleArchive = async (roomId) => {
    setArchivingId(roomId);
    try {
      // PUT /api/admin/rooms/{id}/archive
      await apiClient.put(`/api/admin/rooms/${roomId}/archive`);
      setRooms((prev) => prev.map((r) => (r.id === roomId ? { ...r, archived: true } : r)));
    } catch (err) {
      console.error('Failed to archive room', err);
    } finally {
      setArchivingId(null);
    }
  };

  if (loading) return <p className="text-sm text-slate-400">Loading rooms…</p>;
  if (error) return <p className="text-sm text-red-600">{error}</p>;

  return (
    <div className="bg-white border border-slate-200 rounded-xl overflow-hidden">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-500 text-xs uppercase tracking-wide">
          <tr>
            <th className="text-left px-4 py-2.5 font-medium">Room</th>
            <th className="text-left px-4 py-2.5 font-medium">Members</th>
            <th className="text-left px-4 py-2.5 font-medium">Status</th>
            <th className="text-right px-4 py-2.5 font-medium">Action</th>
          </tr>
        </thead>
        <tbody>
          {rooms.map((r) => (
            <tr key={r.id} className="border-t border-slate-100">
              <td className="px-4 py-2.5 font-medium text-slate-800">{r.name}</td>
              <td className="px-4 py-2.5 text-slate-500">{r.memberCount}</td>
              <td className="px-4 py-2.5">
                <span
                  className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium ${
                    r.archived ? 'bg-slate-100 text-slate-500' : 'bg-green-100 text-green-700'
                  }`}
                >
                  {r.archived ? 'Archived' : 'Active'}
                </span>
              </td>
              <td className="px-4 py-2.5 text-right">
                <button
                  onClick={() => handleArchive(r.id)}
                  disabled={r.archived || archivingId === r.id}
                  className="text-xs font-medium text-red-600 hover:text-red-700 disabled:text-slate-300 transition-colors"
                >
                  Archive
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default RoomTable;
