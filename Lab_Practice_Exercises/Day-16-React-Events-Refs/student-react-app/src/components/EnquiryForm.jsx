import { useRef, useState } from 'react'
import { validateEnquiry } from '../utils/enquiry.js'

// EnquiryForm component: a small form showing the submit event.
// onSubmit calls event.preventDefault() so the browser does not
// reload the page, then the enquiry is validated and added to the
// list below. Both inputs are controlled - their value comes from
// state and onChange updates that state on every keystroke.
function EnquiryForm() {
  const [name, setName] = useState('')
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [enquiries, setEnquiries] = useState([])
  const nameInputRef = useRef(null)

  function handleSubmit(event) {
    event.preventDefault()
    const problem = validateEnquiry(name, message)
    if (problem !== '') {
      setError(problem)
      return
    }
    setError('')
    setEnquiries((previous) => [
      ...previous,
      { id: Date.now(), name: name.trim(), message: message.trim() },
    ])
    setName('')
    setMessage('')
    // Ref: move focus back to the name field for the next enquiry.
    nameInputRef.current?.focus()
  }

  return (
    <section className="enquiry-panel">
      <h2>Student Enquiry</h2>
      <form onSubmit={handleSubmit} noValidate>
        <label className="form-field">
          Your name
          <input
            ref={nameInputRef}
            type="text"
            value={name}
            onChange={(event) => setName(event.target.value)}
            placeholder="e.g. Munna Kumar"
          />
        </label>
        <label className="form-field">
          Message
          <textarea
            value={message}
            onChange={(event) => setMessage(event.target.value)}
            placeholder="e.g. When does the next lab session start?"
            rows="3"
          />
        </label>
        {error !== '' && <p className="form-error">{error}</p>}
        <button type="submit" className="btn">
          Submit enquiry
        </button>
      </form>
      {enquiries.length > 0 && (
        <ul className="enquiry-list">
          {enquiries.map((enquiry) => (
            <li key={enquiry.id}>
              <strong>{enquiry.name}:</strong> {enquiry.message}
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

export default EnquiryForm
