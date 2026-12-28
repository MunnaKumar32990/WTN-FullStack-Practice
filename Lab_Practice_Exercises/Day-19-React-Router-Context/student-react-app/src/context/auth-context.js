import { createContext } from 'react'

// The context object itself, kept in its own file so the
// provider component and the useAuth hook can both import it.
const AuthContext = createContext(null)

export default AuthContext
