// StudentDetails component: full details view for one student.
// The detail page (/students/:id) finds the student from the
// URL parameter and passes the record in as a prop.
function StudentDetails({ student }) {
  if (!student) {
    return null
  }

  return (
    <section className="student-details-panel">
      <h2>Student Details</h2>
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
          <dd>{student.marks}</dd>
        </div>
      </dl>
    </section>
  )
}

export default StudentDetails
