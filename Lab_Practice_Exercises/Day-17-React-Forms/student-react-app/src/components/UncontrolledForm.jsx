import { useRef, useState } from 'react'
import FormField from './FormField.jsx'

// UncontrolledForm shows the other approach: the inputs keep
// their own values in the DOM (defaultValue sets the starting
// value), and React reads them through refs only when the form
// is submitted. Typing here does not re-render the component,
// but live validation is not possible either - the values are
// only known at submit time.
function UncontrolledForm() {
  const formRef = useRef(null)
  const nameRef = useRef(null)
  const courseRef = useRef(null)
  const feedbackRef = useRef(null)
  const [error, setError] = useState('')
  const [submitted, setSubmitted] = useState(null)

  function handleSubmit(event) {
    event.preventDefault()
    const name = nameRef.current.value.trim()
    const course = courseRef.current.value
    const feedback = feedbackRef.current.value.trim()

    if (name === '') {
      setError('Please enter your name.')
      setSubmitted(null)
      nameRef.current.focus()
      return
    }
    if (course === '') {
      setError('Please choose a course.')
      setSubmitted(null)
      courseRef.current.focus()
      return
    }

    setError('')
    setSubmitted({ name, course, feedback })
  }

  function handleReset() {
    // The DOM owns these values, so resetting means asking the
    // form element itself to reset.
    formRef.current?.reset()
    setError('')
    setSubmitted(null)
    nameRef.current?.focus()
  }

  return (
    <section className="uncontrolled-panel">
      <h2>Course Preference (Uncontrolled)</h2>
      <p>
        Uncontrolled form - values are read from refs on submit, not held in
        state while typing.
      </p>
      <form ref={formRef} onSubmit={handleSubmit} noValidate>
        <FormField label="Your name" htmlFor="pref-name">
          <input
            id="pref-name"
            ref={nameRef}
            type="text"
            defaultValue=""
            placeholder="e.g. Munna Kumar"
          />
        </FormField>
        <FormField label="Preferred course" htmlFor="pref-course">
          <select id="pref-course" ref={courseRef} defaultValue="">
            <option value="">Select course</option>
            <option value="Java Programming">Java Programming</option>
            <option value="Spring Boot">Spring Boot</option>
            <option value="React">React</option>
            <option value="Angular">Angular</option>
          </select>
        </FormField>
        <FormField label="Feedback (optional)" htmlFor="pref-feedback">
          <textarea
            id="pref-feedback"
            ref={feedbackRef}
            defaultValue=""
            rows="3"
            placeholder="Anything you want to add?"
          />
        </FormField>
        {error !== '' && (
          <p className="form-error" role="alert">
            {error}
          </p>
        )}
        <div className="form-buttons">
          <button type="submit" className="btn">
            Save preference
          </button>
          <button type="button" className="btn" onClick={handleReset}>
            Reset
          </button>
        </div>
      </form>
      {submitted && (
        <div className="submitted-panel">
          <h3>Preference saved</h3>
          <p>
            {submitted.name} chose <strong>{submitted.course}</strong>
            {submitted.feedback !== '' && <> - "{submitted.feedback}"</>}
          </p>
        </div>
      )}
    </section>
  )
}

export default UncontrolledForm
