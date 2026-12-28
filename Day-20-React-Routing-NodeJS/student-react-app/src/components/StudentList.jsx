import StudentCard from './StudentCard.jsx'

// StudentList component: renders the students it receives as a
// grid of cards. Each card links to that student's detail
// route, /students/:id.
function StudentList({ students }) {
  if (students.length === 0) {
    return (
      <section className="student-list">
        <h2>Students (0)</h2>
        <p className="student-list-empty">
          No students match your search.
        </p>
      </section>
    )
  }

  return (
    <section className="student-list">
      <h2>Students ({students.length})</h2>
      <div className="student-grid">
        {students.map((student) => (
          <StudentCard
            key={student.id}
            id={student.id}
            name={student.name}
            department={student.department}
            email={student.email}
            marks={student.marks}
          />
        ))}
      </div>
    </section>
  )
}

export default StudentList
