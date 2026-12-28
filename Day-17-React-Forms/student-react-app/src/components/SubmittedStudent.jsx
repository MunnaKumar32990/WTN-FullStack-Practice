import { gradeFor, resultFor } from '../utils/marks.js'

// SubmittedStudent shows the details of the student who was just
// registered through the form, including the generated id and
// the grade derived from the submitted marks.
function SubmittedStudent({ student }) {
  if (!student) {
    return null
  }

  return (
    <section className="submitted-panel" aria-live="polite">
      <h2>Registered Successfully</h2>
      <dl className="student-details">
        <div>
          <dt>Student ID</dt>
          <dd>{student.id}</dd>
        </div>
        <div>
          <dt>Name</dt>
          <dd>{student.name}</dd>
        </div>
        <div>
          <dt>Department</dt>
          <dd>{student.department}</dd>
        </div>
        <div>
          <dt>Email</dt>
          <dd>{student.email}</dd>
        </div>
        <div>
          <dt>Marks</dt>
          <dd>
            {student.marks} - Grade {gradeFor(student.marks)} (
            {resultFor(student.marks)})
          </dd>
        </div>
      </dl>
    </section>
  )
}

export default SubmittedStudent
