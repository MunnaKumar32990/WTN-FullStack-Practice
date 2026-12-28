import { useState } from 'react'
import FormField from './FormField.jsx'
import { validateStudentForm } from '../utils/validation.js'

const DEPARTMENTS = ['CSE', 'ECE', 'EEE', 'MECH', 'CIVIL']

const EMPTY_FORM = { name: '', department: '', email: '', marks: '' }

// StudentRegistrationForm is a controlled form: every field's
// value lives in one state object, and a single change handler
// updates it using the input's name as the key. Because React
// owns the values, validation can run on every render and the
// error under a field clears as soon as the value is fixed.
function StudentRegistrationForm({ onRegister }) {
  const [values, setValues] = useState(EMPTY_FORM)
  const [touched, setTouched] = useState({})

  const errors = validateStudentForm(values)

  // One handler for all fields: [name] is a computed property,
  // so typing in the email box updates only values.email.
  function handleChange(event) {
    const { name, value } = event.target
    setValues((previous) => ({ ...previous, [name]: value }))
  }

  // An error is shown only after the field has been visited
  // (blur) or a submit has been attempted, so the form does not
  // open covered in error messages.
  function handleBlur(event) {
    const { name } = event.target
    setTouched((previous) => ({ ...previous, [name]: true }))
  }

  function errorFor(field) {
    return touched[field] ? errors[field] : undefined
  }

  function handleSubmit(event) {
    event.preventDefault()
    if (Object.keys(errors).length > 0) {
      setTouched({ name: true, department: true, email: true, marks: true })
      return
    }
    onRegister({
      name: values.name.trim(),
      department: values.department,
      email: values.email.trim(),
      marks: Number(values.marks),
    })
    setValues(EMPTY_FORM)
    setTouched({})
  }

  function handleReset() {
    setValues(EMPTY_FORM)
    setTouched({})
  }

  return (
    <section className="registration-panel">
      <h2>Student Registration</h2>
      <p>
        Controlled form - the values are held in React state and validated
        before the student is added to the list below.
      </p>
      <form onSubmit={handleSubmit} noValidate>
        <FormField label="Student name" htmlFor="reg-name" error={errorFor('name')}>
          <input
            id="reg-name"
            name="name"
            type="text"
            value={values.name}
            onChange={handleChange}
            onBlur={handleBlur}
            placeholder="e.g. Kavya Iyer"
          />
        </FormField>
        <FormField
          label="Department"
          htmlFor="reg-department"
          error={errorFor('department')}
        >
          <select
            id="reg-department"
            name="department"
            value={values.department}
            onChange={handleChange}
            onBlur={handleBlur}
          >
            <option value="">Select department</option>
            {DEPARTMENTS.map((department) => (
              <option key={department} value={department}>
                {department}
              </option>
            ))}
          </select>
        </FormField>
        <FormField label="Email" htmlFor="reg-email" error={errorFor('email')}>
          <input
            id="reg-email"
            name="email"
            type="email"
            value={values.email}
            onChange={handleChange}
            onBlur={handleBlur}
            placeholder="e.g. kavya@example.com"
          />
        </FormField>
        <FormField label="Marks (0-100)" htmlFor="reg-marks" error={errorFor('marks')}>
          <input
            id="reg-marks"
            name="marks"
            type="number"
            min="0"
            max="100"
            step="0.5"
            value={values.marks}
            onChange={handleChange}
            onBlur={handleBlur}
            placeholder="e.g. 85"
          />
        </FormField>
        <div className="form-buttons">
          <button type="submit" className="btn">
            Register student
          </button>
          <button type="button" className="btn" onClick={handleReset}>
            Reset
          </button>
        </div>
      </form>
    </section>
  )
}

export default StudentRegistrationForm
