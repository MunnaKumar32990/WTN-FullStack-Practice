import { gradeFor, resultFor } from '../utils/marks.js'

// StudentCard component: one reusable card for a single student.
// The parent passes each value as an individual prop - name,
// department, email and marks - and the card derives the grade
// and pass/fail result from the marks prop. Props are read-only:
// the card displays what it receives and never changes it.
// The View details button reports the click back to App through
// the onSelect callback prop.
function StudentCard({ name, department, email, marks, isSelected, onSelect }) {
  const grade = gradeFor(marks)
  const result = resultFor(marks)

  return (
    <article className={isSelected ? 'student-card student-card-selected' : 'student-card'}>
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
      <button type="button" className="btn student-card-button" onClick={onSelect}>
        {isSelected ? 'Showing details' : 'View details'}
      </button>
    </article>
  )
}

export default StudentCard
