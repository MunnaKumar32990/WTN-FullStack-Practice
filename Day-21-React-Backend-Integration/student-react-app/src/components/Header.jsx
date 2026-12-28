import { Link, NavLink, useNavigate } from 'react-router-dom'
import useAuth from '../context/useAuth.js'

// Header component: title, navigation links and the current
// user, shown on every page through the Layout route.
//
// NavLink is like Link but knows whether its route is active,
// so the current page can be highlighted. The className prop
// receives { isActive } and returns the class to apply. The
// `end` prop on Home stops "/" from matching every route.
function Header() {
  const { user, isLoggedIn, logout } = useAuth()
  const navigate = useNavigate()

  const navClassName = ({ isActive }) =>
    isActive ? 'nav-link nav-link-active' : 'nav-link'

  const handleLogout = () => {
    logout()
    navigate('/')
  }

  return (
    <header className="app-header">
      <h1>Student Management System</h1>
      <p>React frontend - Day 21: React Evaluation and Backend Integration</p>
      <nav className="app-nav" aria-label="Main navigation">
        <NavLink to="/" end className={navClassName}>
          Home
        </NavLink>
        <NavLink to="/students" className={navClassName}>
          Students
        </NavLink>
        <NavLink to="/courses" className={navClassName}>
          Courses
        </NavLink>
        <NavLink to="/about" className={navClassName}>
          About
        </NavLink>
        <span className="app-nav-auth">
          {isLoggedIn ? (
            <>
              <span className="nav-user">
                {user.name} ({user.role})
              </span>
              <button type="button" className="btn" onClick={handleLogout}>
                Logout
              </button>
            </>
          ) : (
            <Link to="/login" className="nav-link">
              Login
            </Link>
          )}
        </span>
      </nav>
    </header>
  )
}

export default Header
