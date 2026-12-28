import { useEffect, useMemo, useState } from 'react'
import AuthContext from './auth-context.js'
import {
  AUTH_STORAGE_KEY,
  createUser,
  parseStoredUser,
} from '../utils/auth.js'

// AuthContext shares the logged-in user with the whole app.
//
// Without context, App would have to pass `user`, `login` and
// `logout` down through Layout and Header to every page that
// needs them - prop drilling through components that do not
// care about auth themselves. With context, any component
// inside AuthProvider can call useAuth() and read the value
// directly.
//
// Demo login only: no password, no server check. The user is
// saved in localStorage so a page refresh keeps the session;
// a real app would store a backend-issued token instead.

export function AuthProvider({ children }) {
  // Lazy initial state: read localStorage once, on first render.
  const [user, setUser] = useState(() =>
    parseStoredUser(localStorage.getItem(AUTH_STORAGE_KEY)),
  )

  // Keep localStorage in step with the context value.
  useEffect(() => {
    if (user) {
      localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(user))
    } else {
      localStorage.removeItem(AUTH_STORAGE_KEY)
    }
  }, [user])

  const value = useMemo(
    () => ({
      user,
      isLoggedIn: user !== null,
      login: (details) => setUser(createUser(details)),
      logout: () => setUser(null),
    }),
    [user],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
