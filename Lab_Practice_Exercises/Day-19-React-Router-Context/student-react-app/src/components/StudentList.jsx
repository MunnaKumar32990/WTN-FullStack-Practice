import StudentCard from './StudentCard.jsx'

// StudentList component: renders the students it receives as a
// grid of cards. Day 18 rendered each card through the
// withLogger HOC; today the focus is routing and context, so
// the cards render directly again.
function StudentList({ students, selectedId, onSelect }) {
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
            name={student.name}
            department={student.department}
            email={student.email}
            marks={student.marks}
            isSelected={student.id === selectedId}
            onSelect={() => onSelect(student)}
          />
        ))}
      </div>
    </section>
  )
}

export default StudentList
