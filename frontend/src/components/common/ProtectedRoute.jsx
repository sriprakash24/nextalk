import { useSelector } from 'react-redux';
import { Navigate } from 'react-router-dom';

// Wrap any route that requires login. Pass requireRole="ADMIN" to also
// gate it by role (e.g. AdminDashboard).
const ProtectedRoute = ({ children, requireRole }) => {
  const { isLoggedIn, user } = useSelector((state) => state.auth);

  if (!isLoggedIn) {
    return <Navigate to="/login" replace />;
  }

  if (requireRole && user?.role !== requireRole) {
    return <Navigate to="/chat" replace />;
  }

  return children;
};

export default ProtectedRoute;
