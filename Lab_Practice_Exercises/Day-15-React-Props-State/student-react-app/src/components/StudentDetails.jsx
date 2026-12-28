// StudentDetails component: full details view for one student,
// passed in as a prop. App shows the first student's details below
// the list; selecting a student interactively comes with state in
// the next exercise.
function StudentDetails({ student }) {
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
