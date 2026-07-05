import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { setRooms, setActiveRoom, addRoom } from '../../store/chatSlice';
import { getRooms, createRoom } from '../../services/chatService';

const Sidebar = () => {
  const dispatch = useDispatch();
  const rooms = useSelector((state) => state.chat.rooms);
  const activeRoomId = useSelector((state) => state.chat.activeRoomId);
  const onlineUsers = useSelector((state) => state.chat.onlineUsers);

  const [showNewRoom, setShowNewRoom] = useState(false);
  const [newRoomName, setNewRoomName] = useState('');
  const [creating, setCreating] = useState(false);

  useEffect(() => {
    getRooms()
      .then((data) => dispatch(setRooms(data)))
      .catch((err) => console.error('Failed to load rooms', err));
  }, [dispatch]);

  const handleSelectRoom = (roomId) => dispatch(setActiveRoom(roomId));

  const handleCreateRoom = async (e) => {
    e.preventDefault();
    const name = newRoomName.trim();
    if (!name) return;
    setCreating(true);
    try {
      const room = await createRoom(name);
      dispatch(addRoom(room));
      dispatch(setActiveRoom(room.id));
      setNewRoomName('');
      setShowNewRoom(false);
    } catch (err) {
      console.error('Failed to create room', err);
    } finally {
      setCreating(false);
    }
  };

  return (
    <aside className="w-72 border-r border-slate-200 bg-white flex flex-col h-full shrink-0">
      <div className="flex items-center justify-between px-4 py-3 border-b border-slate-100">
        <h3 className="text-sm font-semibold text-slate-700">Conversations</h3>
        <button
          onClick={() => setShowNewRoom((v) => !v)}
          title="New conversation"
          className="w-7 h-7 rounded-full bg-brand-50 text-brand-600 hover:bg-brand-100 flex items-center justify-center transition-colors"
        >
          +
        </button>
      </div>

      {showNewRoom && (
        <form onSubmit={handleCreateRoom} className="px-4 py-2 border-b border-slate-100 flex gap-2">
          <input
            autoFocus
            value={newRoomName}
            onChange={(e) => setNewRoomName(e.target.value)}
            placeholder="Room name"
            className="flex-1 text-sm rounded-lg border border-slate-300 px-2 py-1.5 focus:outline-none focus:ring-2 focus:ring-brand-500"
          />
          <button
            type="submit"
            disabled={creating}
            className="text-xs font-medium bg-brand-600 hover:bg-brand-700 text-white rounded-lg px-3"
          >
            Add
          </button>
        </form>
      )}

      <div className="flex-1 overflow-y-auto thin-scroll">
        {rooms.length === 0 ? (
          <p className="text-xs text-slate-400 px-4 py-3">No conversations yet.</p>
        ) : (
          rooms.map((room) => (
            <button
              key={room.id}
              onClick={() => handleSelectRoom(room.id)}
              className={`w-full text-left px-4 py-3 border-b border-slate-50 flex items-center justify-between gap-2 transition-colors ${
                room.id === activeRoomId ? 'bg-brand-50' : 'hover:bg-slate-50'
              }`}
            >
              <div className="min-w-0">
                <p className="text-sm font-medium text-slate-800 truncate">{room.name}</p>
                <p className="text-xs text-slate-400 truncate">{room.lastMessage || 'No messages yet'}</p>
              </div>
              {room.unreadCount > 0 && (
                <span className="shrink-0 bg-brand-600 text-white text-[11px] font-semibold rounded-full min-w-[18px] h-[18px] px-1 flex items-center justify-center">
                  {room.unreadCount > 99 ? '99+' : room.unreadCount}
                </span>
              )}
            </button>
          ))
        )}
      </div>

      {onlineUsers.length > 0 && (
        <div className="border-t border-slate-100 px-4 py-3">
          <h4 className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-2">
            Online
          </h4>
          <div className="flex flex-wrap gap-2">
            {onlineUsers.map((u) => (
              <span
                key={u.id}
                className="flex items-center gap-1.5 text-xs text-slate-600 bg-slate-50 rounded-full px-2 py-1"
              >
                <span className="w-1.5 h-1.5 rounded-full bg-green-500" />
                {u.username}
              </span>
            ))}
          </div>
        </div>
      )}
    </aside>
  );
};

export default Sidebar;
