import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import useAuth from '../context/useAuth.js'
import { ROLES, validateLoginForm } from '../utils/auth.js'

// Login page (route "/login"): the demo sign-in form.
//
// Submitting stores the user in AuthContext through login(),
// then navigates to wherever the visitor was heading. When
// ProtectedRoute sent them here, that destination arrives in
// location.state.from; otherwise they land on the Students
// page. `replace` keeps /login out of the history stack.
function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const [form, setForm] = useState({ name: '', email: '', role: 'student' })
  const [errors, setErrors] = useState({})

  const from = location.state?.from?.pathname ?? '/students'

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((previous) => ({ ...previous, [name]: value }))
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    const validationErrors = validateLoginForm(form)
    setErrors(validationErrors)
    if (Object.keys(validationErrors).length > 0) {
      return
    }
    login(form)
    navigate(from, { replace: true })
  }

  return (
    <section className="page-panel login-panel">
      <h2>Login</h2>
      <p>
        Demo login for the Context API exercise: enter any name and
        email and pick a role. No password is asked for, and nothing
        leaves the browser.
      </p>
      <form onSubmit={handleSubmit} noValidate>
        <div className="form-field">
          <label htmlFor="login-name">Name</label>
          <input
            id="login-name"
            name="name"
            type="text"
            value={form.name}
            onChange={handleChange}
            placeholder="e.g. Munna Kumar"
          />
          {errors.name && <p className="form-error">{errors.name}</p>}
        </div>
        <div className="form-field">
          <label htmlFor="login-email">Email</label>
          <input
            id="login-email"
            name="email"
            type="email"
            value={form.email}
            onChange={handleChange}
            placeholder="e.g. munna@example.com"
          />
          {errors.email && <p className="form-error">{errors.email}</p>}
        </div>
        <div className="form-field">
          <label htmlFor="login-role">Role</label>
          <select
            id="login-role"
            name="role"
            value={form.role}
            onChange={handleChange}
          >
            {ROLES.map((role) => (
              <option key={role} value={role}>
                {role}
              </option>
            ))}
          </select>
          {errors.role && <p className="form-error">{errors.role}</p>}
        </div>
        <div className="form-buttons">
          <button type="submit" className="btn">
            Login
          </button>
        </div>
      </form>
    </section>
  )
}

export default LoginPage
