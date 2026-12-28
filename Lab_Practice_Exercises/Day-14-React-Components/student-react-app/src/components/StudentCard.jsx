// StudentCard component: one reusable card for a single student.
// StudentList renders one card per record, passing the student
// object in as a prop, so the same markup is reused five times
// instead of being copy-pasted for every student.
function StudentCard({ student }) {
  return (
    <article className="student-card">
      <h3>{student.name}</h3>
      <p className="student-card-department">{student.department}</p>
      <dl className="student-card-details">
        <div>
          <dt>Email</dt>
          <dd>{student.email}</dd>
        </div>
        <div>
          <dt>Marks</dt>
          <dd>{student.marks}</dd>
        </div>
      </dl>
    </article>
  )
}

export default StudentCard
