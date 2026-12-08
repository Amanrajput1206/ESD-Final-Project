import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login?logged_out=1');
  };

  return (
    <header className="navbar">
      <Link to="/courses" className="brand">Academic ERP</Link>
      {user && (
        <nav className="nav-links">
          <NavLink to="/courses" end>Courses</NavLink>
          {isAdmin && <NavLink to="/courses/new">Create course</NavLink>}
        </nav>
      )}
      <div className="nav-user">
        {user && (
          <>
            <span className="user-name" title={user.email}>{user.name}</span>
            <span className={`badge ${isAdmin ? 'badge-admin' : 'badge-user'}`}>
              {isAdmin ? 'Admin' : 'Normal User'}
            </span>
            <button className="btn btn-ghost" onClick={handleLogout}>Log out</button>
          </>
        )}
      </div>
    </header>
  );
}
