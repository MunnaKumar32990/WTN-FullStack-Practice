import { Link } from 'react-router-dom'

// Breadcrumbs: a small trail showing where the current page
// sits in the route hierarchy, e.g. Home / Students / Priya
// Nair. The caller passes items as { label, to }; the last
// item is the current page, so it is plain text with
// aria-current instead of a link.
function Breadcrumbs({ items }) {
  return (
    <nav className="breadcrumbs" aria-label="Breadcrumb">
      <ol>
        {items.map((item, index) => {
          const isLast = index === items.length - 1
          return (
            <li key={`${item.label}-${index}`}>
              {isLast || !item.to ? (
                <span aria-current="page">{item.label}</span>
              ) : (
                <Link to={item.to}>{item.label}</Link>
              )}
            </li>
          )
        })}
      </ol>
    </nav>
  )
}

export default Breadcrumbs
