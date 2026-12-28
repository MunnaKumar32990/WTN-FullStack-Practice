import { Outlet, useLocation } from 'react-router-dom'
import Header from './Header.jsx'
import Footer from './Footer.jsx'

// Layout route: the shared frame for every page. Header and
// Footer stay mounted while the matched child page renders in
// <Outlet />.
//
// Route transition: the outlet is wrapped in a div keyed by
// the current pathname. Changing the key makes React mount a
// fresh wrapper on every navigation, which restarts the CSS
// fade-and-rise animation in App.css. The header and footer
// are outside the wrapper, so only the page content animates.
// The animation is disabled for users who prefer reduced
// motion (see the media query in App.css).
function Layout() {
  const location = useLocation()

  return (
    <main className="app">
      <Header />
      <div key={location.pathname} className="page-transition">
        <Outlet />
      </div>
      <Footer />
    </main>
  )
}

export default Layout
