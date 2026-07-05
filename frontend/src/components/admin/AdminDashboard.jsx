import { Link } from 'react-router-dom';
import UserTable from './UserTable';
import RoomTable from './RoomTable';

const AdminDashboard = () => {
  return (
    <div className="h-screen overflow-y-auto bg-slate-50">
      <div className="max-w-5xl mx-auto px-6 py-8">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h1 className="text-xl font-bold text-slate-900">Admin dashboard</h1>
            <p className="text-sm text-slate-500">Manage users and conversations.</p>
          </div>
          <Link to="/chat" className="text-sm font-medium text-brand-600 hover:underline">
            ← Back to chat
          </Link>
        </div>

        <section className="mb-8">
          <h2 className="text-sm font-semibold text-slate-700 mb-3">Users</h2>
          <UserTable />
        </section>

        <section>
          <h2 className="text-sm font-semibold text-slate-700 mb-3">Rooms</h2>
          <RoomTable />
        </section>
      </div>
    </div>
  );
};

export default AdminDashboard;
