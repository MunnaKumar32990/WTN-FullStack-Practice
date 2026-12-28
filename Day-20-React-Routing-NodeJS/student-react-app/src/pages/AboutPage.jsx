import { Link } from 'react-router-dom'

// About page (route "/about", public): what this frontend is
// and how today's topics - nested/dynamic routing, transitions
// and the NodeJS server - are used.
function AboutPage() {
  return (
    <section className="page-panel">
      <h2>About</h2>
      <p>
        This is the React frontend for the Student Management System,
        built exercise by exercise: components and JSX, props and
        state, events and refs, forms, higher order components and
        render props, Context API with React Router, and now
        nested and dynamic routing with route transitions.
      </p>
      <p>
        The Students and Courses sections are nested routes: a
        layout route renders the section frame and the list,
        detail and registration pages render into its outlet.
        Detail pages are dynamic routes - /students/:id and
        /courses/:courseId read the id from the URL with
        useParams, so every student and course has a shareable
        address. A short CSS transition animates each page
        change, and it is switched off for reduced-motion users.
      </p>
      <p>
        The whole Students branch is protected: guests who open
        any of its pages are sent to <Link to="/login">Login</Link>{' '}
        and brought back after signing in. The login is a
        front-end demo - any name and email works, and no password
        is asked for or stored. Alongside the frontend, the
        node-server folder runs a small NodeJS HTTP server that
        serves the same student and course records as JSON.
      </p>
    </section>
  )
}

export default AboutPage
