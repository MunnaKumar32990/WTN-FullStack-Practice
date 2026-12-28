import StudentCard from './StudentCard.jsx'
import withLogger from '../hoc/withLogger.jsx'

// The HOC is applied once, outside the component, so the wrapped
// component keeps a stable identity across renders. Creating it
// inside render would remount every card on each keystroke.
const StudentCardWithLogger = withLogger(StudentCard)

// StudentList component: renders the students it receives as a
// grid of cards. Each card goes through withLogger, which logs
// the card's props on every render and reports the entry to App
// through onLog. StudentCard itself is unchanged from Day 17.
function StudentList({ students, selectedId, onSelect, onLog }) {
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
          <StudentCardWithLogger
            key={student.id}
            name={student.name}
            department={student.department}
            email={student.email}
            marks={student.marks}
            isSelected={student.id === selectedId}
            onSelect={() => onSelect(student)}
            onLog={onLog}
          />
        ))}
      </div>
    </section>
  )
}

export default StudentList
