import { Outlet } from 'react-router-dom'
import Header from './Header.jsx'
import Footer from './Footer.jsx'

// Layout route: the shared frame for every page. App declares
// this component as the parent route and the pages as its
// children; React Router renders the matched child page where
// <Outlet /> sits, while Header and Footer stay mounted.
function Layout() {
  return (
    <main className="app">
      <Header />
      <Outlet />
      <Footer />
    </main>
  )
}

export default Layout
