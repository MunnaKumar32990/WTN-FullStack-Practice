// StudentDetails component: full details view for the student
// selected by clicking a card. App passes the selected student
// in as a prop; until one is clicked it shows the first student.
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
