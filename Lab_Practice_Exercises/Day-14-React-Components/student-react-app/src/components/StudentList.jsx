import StudentCard from './StudentCard.jsx'

// StudentList component: renders the student records as a grid of
// StudentCard components. map() turns each record into one card, and
// key gives React a stable identity for every card in the list.
function StudentList({ students }) {
  return (
    <section className="student-list">
      <h2>Students ({students.length})</h2>
      <div className="student-grid">
        {students.map((student) => (
          <StudentCard key={student.id} student={student} />
        ))}
      </div>
    </section>
  )
}

export default StudentList
