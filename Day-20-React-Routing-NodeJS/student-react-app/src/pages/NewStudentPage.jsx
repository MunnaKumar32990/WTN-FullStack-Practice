import { useState } from 'react'
import { Link, useNavigate, useOutletContext } from 'react-router-dom'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import {
  isValidStudentForm,
  validateStudentForm,
} from '../utils/validation.js'

const initialForm = {
  name: '',
  department: '',
  email: '',
  marks: '',
}

// NewStudentPage (route "/students/new"): the registration
// form from Day 17, now living on its own nested route. The
// route is declared before ":id" in App.jsx, so "new" is
// matched as this page and not as a student id.
//
// On a valid submit the student is added through the shared
// state from StudentsLayout and the app navigates straight to
// the new student's dynamic detail page, /students/:id.
function NewStudentPage() {
  const { addStudent } = useOutletContext()
  const navigate = useNavigate()
  const [form, setForm] = useState(initialForm)
  const [touched, setTouched] = useState({})
  const [submitted, setSubmitted] = useState(false)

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

  const handleSubmit = (event) => {
    event.preventDefault()
    setSubmitted(true)
    if (!isValidStudentForm(form)) {
      return
    }
    const student = addStudent({
      name: form.name.trim(),
      department: form.department,
      email: form.email.trim(),
      marks: Number(form.marks),
    })
    navigate(`/students/${student.id}`)
  }

  return (
    <>
      <Breadcrumbs
        items={[
          { label: 'Home', to: '/' },
          { label: 'Students', to: '/students' },
          { label: 'Register student' },
        ]}
      />
      <section className="registration-panel">
        <h2>Register Student</h2>
        <p>
          Add a student to the list. After registering you are
          taken to the new student&apos;s detail page.
        </p>
        <form onSubmit={handleSubmit} noValidate>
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
            {showError('name') && (
              <p className="form-error">{errors.name}</p>
            )}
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
            <button type="submit" className="btn">
              Register
            </button>
            <Link to="/students" className="btn btn-link">
              Cancel
            </Link>
          </div>
        </form>
      </section>
    </>
  )
}

export default NewStudentPage
