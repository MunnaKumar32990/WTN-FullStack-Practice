import { Link } from 'react-router-dom'

// About page (route "/about", public): what this frontend is
// and how it connects to the backend services.
function AboutPage() {
  return (
    <section className="page-panel">
      <h2>About</h2>
      <p>
        This is the React frontend for the Student Management System,
        built exercise by exercise: components and JSX, props and
        state, events and refs, forms, higher order components and
        render props, Context API with React Router, nested and
        dynamic routing, and now integration with the Spring Boot
        backend.
      </p>
      <p>
        Students and Courses are loaded from the backend through
        the Spring Cloud Gateway - the frontend calls
        /api/students, /api/courses and /api/marks, and the gateway
        routes each call to the student, course or marks service.
        Registering, editing and deleting a student sends POST,
        PUT and DELETE requests, and every page handles loading,
        error and empty states while it waits for the backend.
      </p>
      <p>
        The whole Students branch is protected: guests who open
        any of its pages are sent to <Link to="/login">Login</Link>{' '}
        and brought back after signing in. The login is a
        front-end demo - any name and email works, and no password
        is asked for or stored.
      </p>
    </section>
  )
}

export default AboutPage
