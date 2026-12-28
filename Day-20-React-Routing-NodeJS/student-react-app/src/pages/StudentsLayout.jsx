import { NavLink, Outlet } from 'react-router-dom'
import useAuth from '../context/useAuth.js'
import useStudents from '../hooks/useStudents.js'

// StudentsLayout (route "/students", protected): the parent
// route for the Students section. It owns the student data
// through useStudents and shares it with the nested pages
// through the Outlet context, so the list, detail and
// registration pages all work on the same records - a student
// added on /students/new appears in the list and opens at
// /students/:id straight away.
//
// The sub-navigation uses NavLink with `end` on the list link,
// so "All students" is only highlighted on /students itself,
// not on /students/3 or /students/new.
function StudentsLayout() {
  const { user } = useAuth()
  const studentsState = useStudents()

  const subNavClassName = ({ isActive }) =>
    isActive ? 'nav-link nav-link-active' : 'nav-link'

  return (
    <>
      <section className="page-panel">
        <h2>Students</h2>
        <p>
          Logged in as {user.name} ({user.role}). This section is
          behind a protected route, so guests are sent to the
          login page instead of seeing the student records.
        </p>
        <nav className="sub-nav" aria-label="Students">
          <NavLink to="/students" end className={subNavClassName}>
            All students
          </NavLink>
          <NavLink to="/students/new" className={subNavClassName}>
            Register student
          </NavLink>
        </nav>
      </section>
      <Outlet context={studentsState} />
    </>
  )
}

export default StudentsLayout
