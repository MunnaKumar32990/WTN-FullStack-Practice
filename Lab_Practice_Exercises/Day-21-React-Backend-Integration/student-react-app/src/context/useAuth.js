import { useContext } from 'react'
import AuthContext from './auth-context.js'

// Custom hook wrapper around useContext, so components write
// const { user, logout } = useAuth() and get a clear error if
// they are ever rendered outside the provider by mistake.
function useAuth() {
  const context = useContext(AuthContext)
  if (context === null) {
    throw new Error('useAuth must be used inside AuthProvider')
  }
  return context
}

export default useAuth
