import { Link } from 'react-router-dom'

// About page (route "/about", public): what this frontend is
// and how today's two topics, Context and Router, are used.
function AboutPage() {
  return (
    <section className="page-panel">
      <h2>About</h2>
      <p>
        This is the React frontend for the Student Management System,
        built exercise by exercise: components and JSX, props and
        state, events and refs, forms, higher order components and
        render props, and now Context API with React Router.
      </p>
      <p>
        React Router gives each screen its own URL - Home, Students,
        Courses, About and Login - without reloading the page. The
        Context API shares the logged-in user with the header and
        every page, so no component has to pass the user down
        through props it does not use itself.
      </p>
      <p>
        The Students page is protected: guests who open it are sent
        to <Link to="/login">Login</Link> and brought back after
        signing in. The login is a front-end demo - any name and
        email works, and no password is asked for or stored.
      </p>
    </section>
  )
}

export default AboutPage
