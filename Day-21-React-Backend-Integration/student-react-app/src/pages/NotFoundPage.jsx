import { Link } from 'react-router-dom'

// NotFound page (route "*"): the catch-all for unknown URLs,
// so a mistyped address shows a helpful page inside the same
// layout instead of a blank screen.
function NotFoundPage() {
  return (
    <section className="page-panel">
      <h2>Page not found</h2>
      <p>
        The page you asked for does not exist. Check the address, or
        go back to the <Link to="/">Home page</Link>.
      </p>
    </section>
  )
}

export default NotFoundPage
