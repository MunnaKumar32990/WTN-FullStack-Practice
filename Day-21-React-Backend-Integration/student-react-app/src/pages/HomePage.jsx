import { Link } from 'react-router-dom'
import Welcome from '../components/Welcome.jsx'
import useAuth from '../context/useAuth.js'
import { API_BASE_URL } from '../api/client.js'

// Home page (route "/"): the Welcome card plus how this
// frontend connects to the backend. Students and Courses are
// loaded from the Spring Boot services through the gateway;
// nothing on those pages comes from local records any more.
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
          This frontend reads and writes real backend data through{' '}
          <code>{API_BASE_URL}</code> - the Spring Cloud Gateway in
          front of the student, course and marks services. Register
          a student and it is stored in the database, published as
          a Kafka event, and visible in the list straight away. If
          the backend is stopped, the pages show a clear error with
          a Retry button instead of stale data.
        </p>
      </section>
    </>
  )
}

export default HomePage
