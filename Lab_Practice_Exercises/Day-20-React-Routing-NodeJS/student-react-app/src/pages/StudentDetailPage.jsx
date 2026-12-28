import { Link, useOutletContext, useParams } from 'react-router-dom'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import StudentDetails from '../components/StudentDetails.jsx'
import { findStudentById } from '../utils/students.js'

// StudentDetailPage (route "/students/:id"): the dynamic
// route. useParams() reads the ":id" segment from the URL as
// a string, and findStudentById matches it against the
// records shared by StudentsLayout through the Outlet context.
//
// Three states are handled: still loading, a real student, and
// an id that matches nobody (including non-numeric values such
// as /students/abc) - that shows a clear message with a way
// back instead of a blank page.
function StudentDetailPage() {
  const { id } = useParams()
  const { students, loading } = useOutletContext()
  const student = findStudentById(students, id)

  if (loading) {
    return <p className="loading-message">Loading student...</p>
  }

  if (!student) {
    return (
      <>
        <Breadcrumbs
          items={[
            { label: 'Home', to: '/' },
            { label: 'Students', to: '/students' },
            { label: 'Not found' },
          ]}
        />
        <section className="page-panel">
          <h2>Student not found</h2>
          <p>
            No student has id {id}. Check the address, or go back
            to the <Link to="/students">student list</Link>.
          </p>
        </section>
      </>
    )
  }

  const others = students.filter((other) => other.id !== student.id)

  return (
    <>
      <Breadcrumbs
        items={[
          { label: 'Home', to: '/' },
          { label: 'Students', to: '/students' },
          { label: student.name },
        ]}
      />
      <StudentDetails student={student} />
      <p className="back-link">
        <Link to="/students">&larr; Back to all students</Link>
      </p>
      <section className="page-panel">
        <h2>Other students</h2>
        <ul className="detail-links">
          {others.map((other) => (
            <li key={other.id}>
              <Link to={`/students/${other.id}`}>
                {other.name} ({other.department})
              </Link>
            </li>
          ))}
        </ul>
      </section>
    </>
  )
}

export default StudentDetailPage
