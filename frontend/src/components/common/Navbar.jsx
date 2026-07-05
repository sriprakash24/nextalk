import { useDispatch, useSelector } from 'react-redux';
import { useNavigate, Link } from 'react-router-dom';
import { logout } from '../../store/authSlice';

const Navbar = () => {
  const user = useSelector((state) => state.auth.user);
  const dispatch = useDispatch();
  const navigate = useNavigate();

  const handleLogout = () => {
    dispatch(logout());
    navigate('/login');
  };

  const initials = (user?.username || '?').slice(0, 2).toUpperCase();

  return (
    <div className="h-16 border-b border-slate-200 bg-white flex items-center justify-between px-5 shrink-0">
      <div className="flex items-center gap-2">
        <div className="w-8 h-8 rounded-lg bg-brand-600 text-white font-bold text-sm flex items-center justify-center">
          N
        </div>
        <span className="font-semibold text-slate-900">NexTalk</span>
      </div>

      <div className="flex items-center gap-3">
        {user?.role === 'ADMIN' && (
          <Link
            to="/admin"
            className="text-xs font-medium text-slate-500 hover:text-brand-600 transition-colors"
          >
            Admin
          </Link>
        )}

        <div className="w-8 h-8 rounded-full bg-brand-100 text-brand-700 text-xs font-semibold flex items-center justify-center">
          {initials}
        </div>
        <span className="text-sm font-medium text-slate-700 hidden sm:inline">{user?.username}</span>

        <button
          onClick={handleLogout}
          title="Log out"
          className="text-slate-400 hover:text-red-500 transition-colors"
        >
          <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" className="w-5 h-5">
            <path strokeLinecap="round" strokeLinejoin="round" d="M15.75 9V5.25A2.25 2.25 0 0013.5 3h-6a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 007.5 21h6a2.25 2.25 0 002.25-2.25V15M12 9l3 3m0 0l-3 3m3-3H2.25" />
          </svg>
        </button>
      </div>
    </div>
  );
};

export default Navbar;
