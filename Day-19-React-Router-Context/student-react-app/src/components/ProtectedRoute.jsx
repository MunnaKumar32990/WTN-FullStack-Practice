import { Navigate, useLocation } from 'react-router-dom'
import useAuth from '../context/useAuth.js'

// ProtectedRoute guards a page that needs a logged-in user.
//
// If nobody is logged in it renders <Navigate> instead of the
// page, sending the visitor to /login. The current location is
// passed in navigation state as `from`, so after a successful
// login the Login page can send the user back to the page they
// originally asked for. `replace` keeps the guarded URL out of
// the history stack, so Back does not bounce into the guard.
function ProtectedRoute({ children }) {
  const { isLoggedIn } = useAuth()
  const location = useLocation()

  if (!isLoggedIn) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }

  return children
}

export default ProtectedRoute
