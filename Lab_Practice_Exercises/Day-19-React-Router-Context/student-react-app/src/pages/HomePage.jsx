import { Link } from 'react-router-dom'
import Welcome from '../components/Welcome.jsx'
import useAuth from '../context/useAuth.js'
import students from '../data/students.js'
import courses from '../data/courses.js'

// Home page (route "/"): the Welcome card from Day 13 plus a
// short summary. The greeting reads the user from AuthContext,
// showing that context reaches any page without prop drilling.
function HomePage() {
  const { user, isLoggedIn } = useAuth()

  return (
    <>
      <Welcome />
      <section className="page-panel">
        <h2>Home</h2>
        {isLoggedIn ? (
          <p>
            You are logged in as {user.name} ({user.role}). The{' '}
            <Link to="/students">Students page</Link> is open to you.
          </p>
        ) : (
          <p>
            You are browsing as a guest. Home, Courses and About are
            public; the Students page needs a{' '}
            <Link to="/login">login</Link> first.
          </p>
        )}
        <p className="home-summary">
          {students.length} students and {courses.length} courses are
          loaded in this frontend. Use the navigation links above to
          move between pages - the URL changes, but the page never
          reloads.
        </p>
      </section>
    </>
  )
}

export default HomePage
