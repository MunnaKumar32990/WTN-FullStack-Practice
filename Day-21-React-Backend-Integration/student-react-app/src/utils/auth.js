// Pure helpers for the demo login. Keeping the rules here, away
// from the components, makes them easy to follow and reuse.
//
// This is a front-end demo only: any name and email "logs in",
// no password is asked for or stored, and nothing is sent to a
// server. A real application would verify credentials on the
// backend (for example with Spring Security and a JWT, as in
// the backend exercises) and never trust the browser alone.

export const AUTH_STORAGE_KEY = 'student-app-user'

export const ROLES = ['student', 'admin']

// Validation messages for the login form, keyed by field.
// An empty object means the form is valid.
export function validateLoginForm({ name, email, role }) {
  const errors = {}

  if (!name || name.trim() === '') {
    errors.name = 'Name is required.'
  }

  if (!email || email.trim() === '') {
    errors.email = 'Email is required.'
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
    errors.email = 'Enter a valid email address.'
  }

  if (!ROLES.includes(role)) {
    errors.role = 'Select a role.'
  }

  return errors
}

// Build the user object kept in AuthContext after login.
// Values are trimmed and the email is lower-cased so the same
// person always appears the same way in the header.
export function createUser({ name, email, role }) {
  return {
    name: name.trim(),
    email: email.trim().toLowerCase(),
    role,
  }
}

// Read a previously saved user back from storage text. Returns
// null for anything missing or malformed, so a corrupted value
// simply means "not logged in" instead of breaking the app.
export function parseStoredUser(text) {
  if (!text) return null

  try {
    const user = JSON.parse(text)
    if (
      user &&
      typeof user.name === 'string' &&
      user.name.trim() !== '' &&
      typeof user.email === 'string' &&
      user.email.includes('@') &&
      ROLES.includes(user.role)
    ) {
      return createUser(user)
    }
  } catch {
    return null
  }

  return null
}
