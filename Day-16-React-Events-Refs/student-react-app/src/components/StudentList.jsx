import StudentCard from './StudentCard.jsx'

// StudentList component: renders the students it receives as a
// grid of StudentCard components, passing each field as an
// individual prop. Clicking a card's button calls onSelect with
// that student, so App can show the details panel for them.
// When a search matches nothing, it shows a no-results message
// instead of an empty grid.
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
