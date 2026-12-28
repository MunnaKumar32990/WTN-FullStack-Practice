import { Link } from 'react-router-dom'
import { gradeFor, resultFor } from '../utils/marks.js'

// StudentCard component: one reusable card for a single student.
// The parent passes each value as an individual prop - name,
// department, email and marks - and the card derives the grade
// and pass/fail result from the marks prop. Props are read-only:
// the card displays what it receives and never changes it.
// The View details link navigates to the dynamic route
// /students/:id, so a student's details have their own URL
// that can be bookmarked and refreshed.
function StudentCard({ id, name, department, email, marks }) {
  const grade = gradeFor(marks)
  const result = resultFor(marks)

  return (
    <article className="student-card">
      <h3>{name}</h3>
      <p className="student-card-department">{department}</p>
      <dl className="student-card-details">
        <div>
          <dt>Email</dt>
          <dd>{email}</dd>
        </div>
        <div>
          <dt>Marks</dt>
          <dd>{marks}</dd>
        </div>
        <div>
          <dt>Grade</dt>
          <dd>
            {grade} ({result})
          </dd>
        </div>
      </dl>
      <Link to={`/students/${id}`} className="btn btn-link student-card-button">
        View details
      </Link>
    </article>
  )
}

export default StudentCard
