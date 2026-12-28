import { useState } from 'react'
import {
  isValidStudentForm,
  validateStudentForm,
} from '../utils/validation.js'

// StudentForm: the controlled registration form from Day 17,
// shared by the register page (POST) and the edit page (PUT).
// It validates on the client first, then hands the values to
// onSubmit and shows any error the backend sends back - for
// example 409 when the email is already registered.
function StudentForm({ initialForm, submitLabel, onSubmit }) {
  const [form, setForm] = useState(initialForm)
  const [touched, setTouched] = useState({})
  const [submitted, setSubmitted] = useState(false)
  const [saving, setSaving] = useState(false)
  const [submitError, setSubmitError] = useState(null)

  const errors = validateStudentForm(form)
  const showError = (field) =>
    (submitted || touched[field]) && errors[field]

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((current) => ({ ...current, [name]: value }))
  }

  const handleBlur = (event) => {
    const { name } = event.target
    setTouched((current) => ({ ...current, [name]: true }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setSubmitted(true)
    setSubmitError(null)
    if (!isValidStudentForm(form)) {
      return
    }
    setSaving(true)
    try {
      await onSubmit({
        name: form.name.trim(),
        department: form.department,
        email: form.email.trim(),
        marks: Number(form.marks),
      })
    } catch (error) {
      setSubmitError(error)
    } finally {
      setSaving(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} noValidate>
      {submitError && (
        <p className="form-error" role="alert">
          {submitError.message}
          {submitError.status > 0 && ` (HTTP ${submitError.status})`}
        </p>
      )}
      <div className="form-field">
        <label htmlFor="student-name">Name</label>
        <input
          id="student-name"
          name="name"
          type="text"
          value={form.name}
          onChange={handleChange}
          onBlur={handleBlur}
          placeholder="e.g. Kavya Iyer"
        />
        {showError('name') && <p className="form-error">{errors.name}</p>}
      </div>
      <div className="form-field">
        <label htmlFor="student-department">Department</label>
        <select
          id="student-department"
          name="department"
          value={form.department}
          onChange={handleChange}
          onBlur={handleBlur}
        >
          <option value="">Select department</option>
          <option value="CSE">CSE</option>
          <option value="ECE">ECE</option>
          <option value="EEE">EEE</option>
          <option value="MECH">MECH</option>
          <option value="CIVIL">CIVIL</option>
        </select>
        {showError('department') && (
          <p className="form-error">{errors.department}</p>
        )}
      </div>
      <div className="form-field">
        <label htmlFor="student-email">Email</label>
        <input
          id="student-email"
          name="email"
          type="email"
          value={form.email}
          onChange={handleChange}
          onBlur={handleBlur}
          placeholder="e.g. kavya@example.com"
        />
        {showError('email') && (
          <p className="form-error">{errors.email}</p>
        )}
      </div>
      <div className="form-field">
        <label htmlFor="student-marks">Marks (0-100)</label>
        <input
          id="student-marks"
          name="marks"
          type="number"
          min="0"
          max="100"
          value={form.marks}
          onChange={handleChange}
          onBlur={handleBlur}
          placeholder="e.g. 85"
        />
        {showError('marks') && (
          <p className="form-error">{errors.marks}</p>
        )}
      </div>
      <div className="form-buttons">
        <button type="submit" className="btn" disabled={saving}>
          {saving ? 'Saving...' : submitLabel}
        </button>
      </div>
    </form>
  )
}

export default StudentForm
